import json
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile
import unittest

HOOKS = pathlib.Path(__file__).resolve().parents[1]
REPO = HOOKS.parents[1]


def run(*args, cwd, check=True):
    return subprocess.run(list(args), cwd=cwd, capture_output=True, text=True, check=check, stdin=subprocess.DEVNULL)


class GitRulesHookTests(unittest.TestCase):
    """임시 git 저장소에 훅을 복사해 PreToolUse 입력 그대로 실행한다."""

    def setUp(self):
        self.tmp = tempfile.mkdtemp(prefix="harness-test-")
        self.repo = os.path.join(self.tmp, "repo")
        os.makedirs(os.path.join(self.repo, "app"))
        shutil.copytree(HOOKS, os.path.join(self.repo, ".claude", "hooks"),
                        ignore=shutil.ignore_patterns("tests", "__pycache__"))
        shutil.copytree(REPO / ".githooks", os.path.join(self.repo, ".githooks"))
        run("git", "init", "-q", "-b", "develop", cwd=self.repo)
        run("git", "config", "user.name", "tester", cwd=self.repo)
        run("git", "config", "user.email", "tester@example.com", cwd=self.repo)
        self.write("app/Main.kt", "fun main() = Unit\n")
        shutil.copyfile(REPO / ".gitignore", os.path.join(self.repo, ".gitignore"))
        run("git", "-c", "core.excludesFile=/dev/null", "add", "-A", cwd=self.repo)
        run("git", "commit", "-q", "-m", "init", cwd=self.repo)
        run("git", "checkout", "-q", "-b", "feature/agent-harness", cwd=self.repo)

    def tearDown(self):
        shutil.rmtree(self.tmp, ignore_errors=True)

    def write(self, path, text, mode="w"):
        with open(os.path.join(self.repo, path), mode) as f:
            f.write(text)

    def hook(self, command, cwd=None):
        payload = json.dumps({"tool_input": {"command": command}, "cwd": cwd or self.repo})
        return subprocess.run(["bash", os.path.join(self.repo, ".claude", "hooks", "check-git-rules.sh")],
                              input=payload, capture_output=True, text=True)

    def direct(self, *args, stdin=None):
        return subprocess.run(["bash", os.path.join(self.repo, ".claude", "hooks", "check-git-rules.sh"), *args],
                              input=stdin, capture_output=True, text=True)

    def assertBlocked(self, result, text):
        self.assertEqual(2, result.returncode, result.stderr)
        self.assertIn(text, result.stderr)

    def test_non_git_command_passes(self):
        self.assertEqual(0, self.hook("ls -la").returncode)
        self.assertEqual(0, self.hook('echo "git commit -m x"').returncode)

    def test_valid_commit_passes(self):
        self.assertEqual(0, self.hook('git commit -m "하네스를 추가한다 #1"').returncode)

    def test_message_format(self):
        self.assertEqual(0, self.direct("--check-message", "하네스를 추가한다 #1").returncode)
        self.assertEqual(0, self.direct("--check-message", "하네스를 추가한다 #1 (#2)").returncode)
        self.assertBlocked(self.direct("--check-message", "하네스 추가"), "이슈 번호")
        self.assertBlocked(self.direct("--check-message", "#1 하네스를 추가한다"), "이슈 번호")
        self.assertBlocked(self.direct("--check-message", "Add harness #1"), "한국어")

    def test_protected_branch_commit_and_push_blocked(self):
        run("git", "checkout", "-q", "develop", cwd=self.repo)
        self.assertBlocked(self.hook('git commit -m "하네스를 추가한다 #1"'), "보호 브랜치")
        self.assertBlocked(self.hook("git push origin develop"), "보호 브랜치")
        self.assertBlocked(self.direct("--check-branch", "develop"), "보호 브랜치")
        self.assertBlocked(self.direct("--check-branch", "main"), "보호 브랜치")
        self.assertBlocked(self.direct("--check-branch", "release"), "보호 브랜치")

    def test_push_to_protected_from_feature_blocked(self):
        self.assertBlocked(self.hook("git push origin HEAD:develop"), "직접 푸시")
        self.assertBlocked(self.hook("git push origin HEAD:release"), "직접 푸시")
        self.assertEqual(0, self.hook("git push -u origin feature/agent-harness").returncode)
        self.assertEqual(0, self.hook("git push -u origin feature/release-auto-deploy").returncode)

    def test_protected_branch_delete_blocked(self):
        for target in ("develop", "main", "release", "refs/heads/release", '"release"'):
            self.assertBlocked(self.hook(f"git push origin --delete {target}"), "삭제하지 않습니다")
        self.assertBlocked(self.hook("git push origin :release"), "삭제하지 않습니다")
        self.assertEqual(0, self.hook("git push origin --delete feature/release-auto-deploy").returncode)

    def test_branch_name(self):
        self.assertBlocked(self.direct("--check-branch", "feature/Agent_Harness"), "브랜치 이름")
        self.assertBlocked(self.direct("--check-branch", "fix/harness"), "브랜치 이름")
        self.assertEqual(0, self.direct("--check-branch", "feature/gradle-skeleton").returncode)

    def test_co_authored_by_blocked_for_any_author(self):
        for author in ("Claude <noreply@anthropic.com>", "Codex <codex@openai.com>", "Gemini <g@example.com>",
                       "홍길동 <hong@example.com>"):
            command = f'git commit -m "하네스를 추가한다 #1" -m "Co-Authored-By: {author}"'
            self.assertBlocked(self.hook(command), "Co-Authored-By")
        self.assertBlocked(self.hook('git commit -m "하네스를 추가한다 #1" --trailer "Co-authored-by: x <x@y>"'),
                           "Co-Authored-By")
        command = "git commit -F - <<'EOF'\n하네스를 추가한다 #1\n\nco-authored-by: Gemini <g@example.com>\nEOF"
        self.assertBlocked(self.hook(command), "Co-Authored-By")

    def test_session_link_blocked(self):
        command = 'git commit -m "하네스를 추가한다 #1" -m "Claude-Session: https://claude.ai/code/session_x"'
        self.assertBlocked(self.hook(command), "AI 표시")
        self.assertBlocked(self.hook('gh pr create --title "하네스를 추가한다 #1" --body "https://claude.ai/code/session_x"'),
                           "AI 표시")

    def test_session_links_blocked_for_any_tool(self):
        for link in ("https://claude.ai/code/session_x", "https://claude.ai/share/abc", "https://chatgpt.com/c/abc",
                     "https://chatgpt.com/codex/tasks/task_e_1", "https://chat.openai.com/c/abc",
                     "https://gemini.google.com/app/abc", "https://g.co/gemini/share/abc"):
            self.assertBlocked(self.direct("--check-body", stdin=f"제목 #1\n\n{link}\n"), "AI 표시")
            self.assertBlocked(self.hook(f'git commit -m "하네스를 추가한다 #1" -m "{link}"'), "AI 표시")
        self.assertEqual(0, self.direct("--check-body", stdin="제목 #1\n\nhttps://github.com/FESTICORE/FestiCore-iOS\n").returncode)

    def test_check_body_for_ci(self):
        self.assertEqual(0, self.direct("--check-body", stdin="하네스를 추가한다 #1\n\n본문\n").returncode)
        self.assertBlocked(self.direct("--check-body", stdin="제목 #1\n\nCo-Authored-By: Gemini <g@example.com>\n"),
                           "Co-Authored-By")

    def test_hook_bypass_blocked(self):
        self.assertBlocked(self.hook('git commit --no-verify -m "하네스를 추가한다 #1"'), "건너뛰는")
        self.assertBlocked(self.hook('git commit -nm "하네스를 추가한다 #1"'), "건너뛰는")
        self.assertBlocked(self.hook("git config core.hooksPath /dev/null"), "core.hooksPath")
        self.assertEqual(0, self.hook("git config core.hooksPath .githooks").returncode)

    def test_ds_store_blocked(self):
        self.write(".DS_Store", "")
        run("git", "add", "-f", ".DS_Store", cwd=self.repo)
        self.assertBlocked(self.hook('git commit -m "하네스를 추가한다 #1"'), ".DS_Store")

    def test_unverified_code_blocked_until_verify_record_matches(self):
        sys.path.insert(0, os.path.join(self.repo, ".claude", "hooks"))
        import harness_state as hs
        self.write("app/Main.kt", "val a = 1\n", "a")
        run("git", "add", "-A", "app", cwd=self.repo)
        self.assertBlocked(self.hook('git commit -m "앱을 바꾼다 #1"'), "검증하지 않은")
        hs.save(self.repo, {"passed": True, "fingerprint": hs.fingerprint(self.repo), "code": hs.code_entries(self.repo)})
        self.assertEqual(0, self.hook('git commit -m "앱을 바꾼다 #1"').returncode)
        self.write("app/Main.kt", "val b = 2\n", "a")
        self.assertBlocked(self.hook('git commit -m "앱을 바꾼다 #1"'), "검증하지 않은")

    def test_harness_files_count_as_code(self):
        sys.path.insert(0, os.path.join(self.repo, ".claude", "hooks"))
        import harness_state as hs
        self.assertTrue(hs.is_code(".claude/hooks/check_git_rules.py"))
        self.assertTrue(hs.is_code(".claude/settings.json"))
        self.assertTrue(hs.is_code("feature/auth/sources/build.gradle.kts"))
        self.assertFalse(hs.is_code(".claude/docs/harness.md"))
        self.assertFalse(hs.is_code("README.md"))

    def test_pre_commit_gate_checks_real_index(self):
        sys.path.insert(0, os.path.join(self.repo, ".claude", "hooks"))
        import harness_state as hs
        hs.install_git_hooks(self.repo)
        self.write("app/Main.kt", "val a = 1\n", "a")
        hs.save(self.repo, {"passed": True, "fingerprint": hs.fingerprint(self.repo), "code": hs.code_entries(self.repo)})
        self.write("app/Main.kt", "val b = 2\n", "a")
        result = run("git", "commit", "-q", "-am", "앱을 바꾼다 #1", cwd=self.repo, check=False)
        self.assertNotEqual(0, result.returncode)
        self.assertIn("검증 게이트", result.stderr)

    def test_docs_only_change_needs_no_verify(self):
        self.write("README.md", "x")
        run("git", "add", "-A", cwd=self.repo)
        self.assertEqual(0, self.hook('git commit -m "문서를 고친다 #1"').returncode)

    def test_stop_guard_blocks_once(self):
        self.write("app/Main.kt", "val a = 1\n", "a")
        guard = os.path.join(self.repo, ".claude", "hooks", "stop_guard.py")
        result = subprocess.run(["python3", "-I", "-S", guard], input=json.dumps({"cwd": self.repo}),
                                capture_output=True, text=True)
        self.assertEqual("block", json.loads(result.stdout)["decision"])
        result = subprocess.run(["python3", "-I", "-S", guard],
                                input=json.dumps({"cwd": self.repo, "stop_hook_active": True}),
                                capture_output=True, text=True)
        self.assertEqual("", result.stdout)


class BoundaryTests(unittest.TestCase):
    """check-boundaries 규칙을 임시 저장소에서 확인한다."""

    def setUp(self):
        self.tmp = tempfile.mkdtemp(prefix="boundary-test-")
        run("git", "init", "-q", cwd=self.tmp)

    def tearDown(self):
        shutil.rmtree(self.tmp, ignore_errors=True)

    def check(self, path, text):
        full = os.path.join(self.tmp, path)
        os.makedirs(os.path.dirname(full), exist_ok=True)
        with open(full, "w") as f:
            f.write(text)
        return run(str(REPO / ".claude" / "scripts" / "check-boundaries"), cwd=self.tmp, check=False)

    def test_room_outside_core_storage_blocked(self):
        result = self.check("feature/auth/sources/src/main/kotlin/A.kt", "import androidx.room.Dao\n")
        self.assertEqual(1, result.returncode)
        self.assertIn("core:storage", result.stdout)
        self.assertEqual(0, self.check("feature/auth/sources/src/main/kotlin/A.kt", "val a = 1\n").returncode)
        self.assertEqual(0, self.check("core/storage/sources/src/main/kotlin/A.kt", "import androidx.room.Dao\n").returncode)

    def test_firebase_initialize_outside_service_config_blocked(self):
        result = self.check("app/src/main/kotlin/A.kt", "val a = FirebaseApp.initializeApp(context, options)\n")
        self.assertEqual(1, result.returncode)
        self.assertIn("service:config", result.stdout)
        self.assertEqual(0, self.check("app/src/main/kotlin/A.kt", "val a = 1\n").returncode)
        path = "service/config/src/main/kotlin/A.kt"
        self.assertEqual(0, self.check(path, "val a = FirebaseApp.initializeApp(context, options)\n").returncode)

    def test_feature_may_depend_only_on_three_interfaces(self):
        path = "feature/festival/sources/build.gradle.kts"
        allowed = [
            'dependencies { implementation(project(":service:analytics:interface")) }\n',
            "dependencies { implementation(projects.service.analytics.`interface`) }\n",
            'dependencies { implementation(project(":core:storage:interface")) }\n',
            'dependencies { implementation(project(":core:location:interface")) }\n',
            "dependencies { implementation(projects.core.location.`interface`) }\n",
        ]
        for text in allowed:
            self.assertEqual(0, self.check(path, text).returncode, text)
        blocked = [
            'dependencies { implementation(project(":service:analytics:sources")) }\n',
            'dependencies { implementation(project(":core:storage:sources")) }\n',
            'dependencies { implementation(project(":core:network:interface")) }\n',
            'dependencies { implementation(project(":core:location:sources")) }\n',
            'dependencies { implementation(project(":core:storage:interfaceX")) }\n',
            'dependencies { implementation(project(":service:analytics:interfaceX")) }\n',
            "dependencies { implementation(projects.service.analytics.sources) }\n",
            "dependencies { implementation(projects.core.network.`interface`) }\n",
        ]
        for text in blocked:
            result = self.check(path, text)
            self.assertEqual(1, result.returncode, text)
            self.assertIn("feature는 service · core를 의존하지 않는다", result.stdout)

    def test_location_api_only_in_location_sources(self):
        text = "import android.location.LocationManager\n"
        result = self.check("feature/festival/sources/src/main/kotlin/A.kt", text)
        self.assertEqual(1, result.returncode)
        self.assertIn("위치 API는 core:location:sources만", result.stdout)
        self.assertEqual(0, self.check("feature/festival/sources/src/main/kotlin/A.kt", "val a = 1\n").returncode)
        self.assertEqual(0, self.check("core/location/sources/src/main/kotlin/A.kt", text).returncode)

    def test_analytics_sources_only_assembled(self):
        text = 'dependencies {\n    implementation(project(":service:analytics:sources"))\n}\n'
        result = self.check("domain/auth/sources/build.gradle.kts", text)
        self.assertEqual(1, result.returncode)
        self.assertIn("조립하는 곳만", result.stdout)
        self.assertEqual(0, self.check("domain/auth/sources/build.gradle.kts", "val a = 1\n").returncode)
        self.assertEqual(0, self.check("service/serviceassembly/build.gradle.kts", text).returncode)
        # 타입 안전 접근자도 같은 규칙으로 막는다.
        for accessor in ["service.analytics", "service.auth", "service.pack", "service.device", "core.network", "core.storage"]:
            text = "dependencies {\n    implementation(projects.%s.sources)\n}\n" % accessor
            result = self.check("domain/auth/sources/build.gradle.kts", text)
            self.assertEqual(1, result.returncode, accessor)
            self.assertIn("조립하는 곳만", result.stdout)
        interface = "dependencies {\n    implementation(projects.service.analytics.`interface`)\n    api(projects.core.network.`interface`)\n}\n"
        self.assertEqual(0, self.check("domain/auth/sources/build.gradle.kts", interface).returncode)
        test_only = "dependencies {\n    testImplementation(projects.core.network.sources)\n}\n"
        self.assertEqual(0, self.check("domain/auth/sources/build.gradle.kts", test_only).returncode)
        accessor = "dependencies {\n    implementation(projects.service.analytics.sources)\n}\n"
        self.assertEqual(0, self.check("service/serviceassembly/build.gradle.kts", accessor).returncode)

    def test_analytics_sdk_outside_analytics_sources_blocked(self):
        for text in ["import com.mixpanel.android.mpmetrics.MixpanelAPI\n", "import io.sentry.Sentry\n"]:
            result = self.check("feature/auth/sources/src/main/kotlin/A.kt", text)
            self.assertEqual(1, result.returncode, text)
            self.assertIn("service:analytics:sources", result.stdout)
        self.assertEqual(0, self.check("feature/auth/sources/src/main/kotlin/A.kt", "val a = 1\n").returncode)
        path = "service/analytics/sources/src/main/kotlin/A.kt"
        self.assertEqual(0, self.check(path, "import com.mixpanel.android.mpmetrics.MixpanelAPI\n").returncode)

    def test_hex_color_outside_tokens_blocked(self):
        result = self.check("feature/home/sources/src/main/kotlin/A.kt", "val c = Color(0xFF111113)\n")
        self.assertEqual(1, result.returncode)
        self.assertIn("디자인 토큰", result.stdout)
        self.assertEqual(1, self.check("feature/home/sources/src/main/kotlin/A.kt", "val c = Color(0XFF111113)\n").returncode)
        self.assertEqual(0, self.check("feature/home/sources/src/main/kotlin/A.kt", "val c = 1\n").returncode)
        token = "ui/designkit/src/main/kotlin/io/festicore/ui/designkit/tokens/FestiCoreSemanticColor.kt"
        self.assertEqual(0, self.check(token, "val c = Color(0xFF111113)\n").returncode)

    def test_feature_depends_on_sources_blocked(self):
        result = self.check("feature/home/sources/build.gradle.kts",
                            "dependencies { implementation(projects.domain.festival.sources) }\n")
        self.assertEqual(1, result.returncode)
        result = self.check("feature/home/sources/build.gradle.kts",
                            "dependencies { implementation(projects.domain.festival.`interface`) }\n")
        self.assertEqual(0, result.returncode)


if __name__ == "__main__":
    unittest.main()

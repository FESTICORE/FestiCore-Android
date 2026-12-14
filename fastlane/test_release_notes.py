"""Play 출시 노트 · 스토어 메타데이터 검사. 실행: python3 -m unittest discover -s fastlane -p 'test_*.py'"""
import os
import tempfile
import unittest

import release_notes

METADATA = os.path.join(os.path.dirname(os.path.abspath(__file__)), "metadata", "android", "ko-KR")


def read(name):
    with open(os.path.join(METADATA, name), encoding="utf-8") as f:
        return f.read().strip()


class ReleaseNotesTest(unittest.TestCase):
    def test_같은_버전은_항상_같은_문구를_고르고_버전을_넣는다(self):
        first = release_notes.play_store("1.0.1")
        self.assertEqual(first, release_notes.play_store("1.0.1"))
        self.assertTrue(first.startswith("[v 1.0.1]\n[개선 사항]\n- "))
        self.assertNotIn("%{version}", first)

    def test_문구_후보는_iOS와_같은_4개이고_모두_500자_이하다(self):
        notes = release_notes.candidates()
        self.assertEqual(4, len(notes))
        for version in ["1.0.0", "1.0.1", "1.2.3", "2.0.0"]:
            self.assertLessEqual(len(release_notes.play_store(version)), release_notes.PLAY_LIMIT)

    def test_출력_폴더에_whatsnew_파일을_만든다(self):
        with tempfile.TemporaryDirectory() as out:
            release_notes.main(["release_notes.py", out, "1.0.1"])
            with open(os.path.join(out, "whatsnew-ko-KR"), encoding="utf-8") as f:
                self.assertEqual(release_notes.play_store("1.0.1"), f.read())

    def test_help는_사용법만_보이고_폴더를_만들지_않는다(self):
        with tempfile.TemporaryDirectory() as cwd:
            before = os.getcwd()
            os.chdir(cwd)
            try:
                release_notes.main(["release_notes.py", "--help"])
                self.assertEqual([], os.listdir(cwd))
            finally:
                os.chdir(before)

    def test_버전을_주지_않으면_빌드_설정의_버전을_읽는다(self):
        self.assertRegex(release_notes.version_name(), r"^\d+\.\d+\.\d+$")


class StoreListingTest(unittest.TestCase):
    def test_Play_스토어_등록정보는_길이_제한을_지킨다(self):
        self.assertLessEqual(len(read("title.txt")), 30)
        self.assertLessEqual(len(read("short_description.txt")), 80)
        self.assertLessEqual(len(read("full_description.txt")), 4000)

    def test_Android에_없는_iOS_기능을_소개하지_않는다(self):
        full = read("full_description.txt")
        for word in ["Live Activity", "잠금화면", "iPhone", "App Store"]:
            self.assertNotIn(word, full)


if __name__ == "__main__":
    unittest.main()

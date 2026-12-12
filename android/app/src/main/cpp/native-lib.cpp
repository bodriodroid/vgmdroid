#include <jni.h>

#include "Root.h"

#include <filesystem>
#include <string>

namespace {
struct RootPointerReset {
  ~RootPointerReset() { pRoot = nullptr; }
};

class AndroidRoot final : public VGMRoot {
 public:
  explicit AndroidRoot(std::filesystem::path outputDir) : outputDir_(std::move(outputDir)) {}

  void UI_setRootPtr(VGMRoot** root) override { *root = this; }

  std::filesystem::path UI_getSaveFilePath(const std::string& filename,
                                           const std::string& = "") override {
    return outputDir_ / filename;
  }

  std::filesystem::path UI_getSaveDirPath(
      const std::filesystem::path& suggestedDir = {}) override {
    return suggestedDir.empty() ? outputDir_ : outputDir_ / suggestedDir;
  }

 private:
  std::filesystem::path outputDir_;
};
}  // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_com_bodriodroid_vgmdroid_MainActivity_nativeScan(
    JNIEnv* env, jobject /* instance */, jstring javaPath) {
  const char* chars = env->GetStringUTFChars(javaPath, nullptr);
  if (chars == nullptr) return env->NewStringUTF("Unable to read selected path.");

  const std::filesystem::path inputPath(chars);
  env->ReleaseStringUTFChars(javaPath, chars);

  try {
    AndroidRoot root(inputPath.parent_path());
    if (!root.init()) return env->NewStringUTF("VGMTrans initialization failed.");
    RootPointerReset reset;

    const bool found = root.openRawFile(inputPath);
    const auto fileCount = root.vgmFiles().size();
    const auto rawCount = root.rawFiles().size();

    const std::string result =
        std::string(found ? "Music data detected.\n" : "No supported music data detected.\n") +
        "Scanned file: " + inputPath.filename().string() + "\n" +
        "Detected VGM entries: " + std::to_string(fileCount) + "\n" +
        "Loaded source files: " + std::to_string(rawCount) + "\n\n" +
        "This Android build currently provides the first native scanning slice. "
        "Collection browsing, playback and MIDI/SF2/DLS export are planned next.";
    return env->NewStringUTF(result.c_str());
  } catch (const std::exception& error) {
    return env->NewStringUTF(error.what());
  } catch (...) {
    return env->NewStringUTF("Unknown native scanning error.");
  }
}

# 📚 Study Tracker

বাংলাভাষী শিক্ষার্থীদের পড়াশোনা, লেকচার এবং শেখার অগ্রগতি এক জায়গায় গুছিয়ে রাখার Android অ্যাপ। এই রিপোজিটরিতে `Study_App_YTDL_v7_with_Calculator.zip` থেকে নেওয়া Android Studio প্রজেক্ট এবং GitHub Actions-এ APK বানানো ও Release-এ প্রকাশের workflow রয়েছে।

## ⬇️ APK ডাউনলোড

<a href="https://github.com/HasibApps/html--1/releases/download/study-app-v1.1.0/Study-Tracker.apk"><strong>⬇️ Study Tracker v1.1.0 APK ডাউনলোড</strong></a> &nbsp; · &nbsp; <a href="https://hasibapps.github.io/html--1/apk.html"><strong>📋 APK লিংক কপি</strong></a>

উপরের **APK লিংক কপি** লিংকে গেলে কপি পেজে থাকা বাটনে চাপলেই সরাসরি ডাউনলোড লিংক clipboard-এ কপি হবে। GitHub README নিজে JavaScript চালায় না, তাই কপি বাটনটি ওই ছোট পেজে রাখা হয়েছে।

- **Release পেজ:** [Study Tracker v1.1.0](https://github.com/HasibApps/html--1/releases/tag/study-app-v1.1.0)
- **APK ফাইল:** [Study-Tracker.apk](https://github.com/HasibApps/html--1/releases/download/study-app-v1.1.0/Study-Tracker.apk)
- **SHA-256 checksum:** [Study-Tracker.apk.sha256](https://github.com/HasibApps/html--1/releases/download/study-app-v1.1.0/Study-Tracker.apk.sha256)
- **GitHub Actions:** [APK build runs](https://github.com/HasibApps/html--1/actions/workflows/build-apk.yml)

> Release asset তৈরি হতে GitHub Actions-এর build শেষ হওয়া পর্যন্ত অপেক্ষা করুন। APKটি ARM64 (`arm64-v8a`) Android ডিভাইসের জন্য।

## ✨ প্রধান ফিচার

- **বিষয় ও অধ্যায় ব্যবস্থাপনা:** বিষয়ভিত্তিক পড়া, পেপার/অধ্যায় ও লেকচার সাজানো; প্রয়োজনমতো শিরোনাম ও নোট সম্পাদনা।
- **পড়ার অগ্রগতি:** লেকচার সম্পন্ন হিসেবে চিহ্নিত করা, বিষয় ও সামগ্রিক অগ্রগতি দেখা, বিস্তারিত অ্যানালিটিক্স।
- **পছন্দের লেকচার ও সাম্প্রতিক তালিকা:** গুরুত্বপূর্ণ লেকচার Favorites-এ রাখা এবং সম্প্রতি খোলা কনটেন্টে দ্রুত ফেরা।
- **ভিডিও প্লেব্যাক ও ডাউনলোড:** অ্যাপের ভিডিও প্লেয়ার, লেকচার ভিডিও লিংক ব্যবস্থাপনা এবং ডাউনলোড করা ভিডিও তালিকা থেকে চালানো। YouTube/অন্যান্য লিংকের ডাউনলোড উৎসের নিয়ম ও কনটেন্টের অধিকার মেনে ব্যবহার করুন।
- **PDF সহায়তা:** পড়ার উপকরণ/PDF লিংক সংরক্ষণ ও PDF দেখার/ডাউনলোড করার সুবিধা।
- **স্মার্ট লিংক ম্যাপিং:** একসঙ্গে একাধিক লেকচারের ভিডিও বা শিট/PDF লিংক এবং লেকচারের নাম ম্যাপ করা।
- **অন্তর্ভুক্ত ক্যালকুলেটর:** ইন্টারনেট ছাড়াই অ্যাপের ভেতর bundled calculator ব্যবহার।
- **ডেটা ব্যাকআপ ও পুনরুদ্ধার:** পড়ার ডেটা export/import করে অন্যত্র সংরক্ষণ বা পুনরুদ্ধার।
- **থিম ও সেটিংস:** অ্যাপের সেটিংস থেকে ব্যবহার-সংক্রান্ত পছন্দ এবং light/dark theme নিয়ন্ত্রণ।

## 📱 অ্যাপের তথ্য

| বিষয় | তথ্য |
| --- | --- |
| অ্যাপের নাম | Study Tracker |
| অ্যাপ সংস্করণ | 1.1 (versionCode 2) |
| Android application ID | `com.aistudio.studytracker.kzrm` |
| ন্যূনতম Android | Android 7.0 (API 24) |
| APK আর্কিটেকচার | ARM64 (`arm64-v8a`) |
| APK স্বাক্ষর | রিপোজিটরির `debug.keystore` দিয়ে স্থির debug certificate |

## 🔏 একই signing certificate

প্রতিটি Actions build একই রিপোজিটরি-সংরক্ষিত `debug.keystore` (`androiddebugkey`, store/key password `android`) দিয়ে sign হয়। তাই keystore ফাইলটি বদলানো বা বাদ দেওয়া হলে আগের APK-এর ওপর update install নাও হতে পারে। Workflow-এর Actions log-এ certificate-এর SHA-256 fingerprint দেখা যায়।

**গুরুত্বপূর্ণ:** এটি পরীক্ষামূলক/সরাসরি ইনস্টলেশনের জন্য debug certificate—Google Play-তে প্রকাশের উপযোগী ব্যক্তিগত release/upload certificate নয়। Play Store-এ প্রকাশ করতে হলে নিরাপদে রাখা নিজস্ব release keystore ও GitHub Actions secrets ব্যবহার করুন; private keystore কখনো public repository-তে রাখবেন না।

## 🛠️ GitHub Actions build

`main`-সহ যেকোনো branch-এ push, অথবা Actions ট্যাব থেকে **Build and publish Study Tracker APK → Run workflow** করলে workflow:

1. Java 21 ও Gradle 9.3.1 সেট করে Android debug APK তৈরি করে;
2. APK এবং SHA-256 checksum-কে ৩০ দিনের Actions artifact হিসেবে রাখে;
3. `study-app-v1.1.0` Release-এ APK ও checksum প্রকাশ/আপডেট করে।

APK build ব্যর্থ হলে workflow run-এর log দেখুন; Release asset কেবল সফল build-এর পরেই পাওয়া যাবে।

## 🧑‍💻 লোকালি build

1. Android Studio/Android SDK এবং Java 21 ইনস্টল করুন।
2. রিপোজিটরিটি clone করে Android Studio-তে খুলুন।
3. Android SDK license গ্রহণ করুন এবং Gradle sync শেষ হতে দিন।
4. `gradle :app:assembleDebug` চালান। APK পাওয়া যাবে `app/build/outputs/apk/debug/app-debug.apk`-এ।

## 📂 সোর্স ও প্রজেক্ট

- Android অ্যাপ: `app/`
- GitHub Actions workflow: `.github/workflows/build-apk.yml`
- একই signing certificate: `debug.keystore`
- মূল সরবরাহকৃত archive: `Study_App_YTDL_v7_with_Calculator.zip`

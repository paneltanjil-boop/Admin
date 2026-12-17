# ETOUR Admin — ফিক্স (v1.1.0)

## কী বদলেছে
- **PIN সরানো হয়েছে।** আগের PIN ডাটাবেসে (`app_settings/admin_pin`) প্রকাশ্য ছিল। এখন Firebase Auth ইমেইল-পাসওয়ার্ড লগইন + `admins/{uid}` যাচাই।
- **হার্ডকোড করা Cloudflare Worker key (`PUSH_ADMIN_KEY`) মুছে ফেলা হয়েছে।** পুশ এখন `notifications/{uid}` লিখলেই Cloud Function পাঠায়।
- সব ইউজার-লেখা টেক্সট (নাম, নোট, স্ক্রিনশট, WhatsApp...) escape করা হয়েছে; `onclick`-এ কেবল নিরাপদ key যায়।
- উইথড্র Approve/Reject এখন এক রিকোয়েস্ট একবারই প্রসেস হয় (আগে দুবার ক্লিকে ডাবল রিফান্ড হতো)। রিফান্ড transaction-এ।
- রেজাল্ট Approve এক ম্যাচে একবারই (ডাবল স্ট্যাটস বন্ধ); ড্র হলে আটকায় (আগে ড্র হলে Player 2 জিতত); Edit করলে এখন bracket ও স্ট্যাটসও আপডেট হয়।
- প্রতিপক্ষ না দিলে একজনের জমা `match_submissions` থেকে দেখা যায় (⚠️ চিহ্নসহ)।
- WhatsApp/GameID এখন `tournament_private` থেকে পড়ে।
- Remove Participant: ফি ঠিকভাবে ফেরত (জয়েনের সময়কার deposit/winning ভাগ অনুযায়ী), সিট কমে, private ডেটা মোছে।
- Force Update: https বাধ্যতামূলক + **APK SHA-256 বাধ্যতামূলক** (ইউজার অ্যাপ হ্যাশ না মিললে ইনস্টল করে না)।
- ব্যালেন্স এডিট, ব্যান, উইথড্র, রেজাল্ট অ্যাপ্রুভ — `admin_audit`-এ লগ হয়।
- মার্কেটপ্লেসে প্রকাশের সময় `sellerUid` বসে।
- APK: release signing (GitHub Secrets), SweetAlert2 অ্যাপের ভেতরে, CSP, বাইরের লিংকে শুধু https/http/mailto/tel।

## আপনাকে যা করতে হবে
1. Firebase Console → Authentication → Users → **Add user** (অ্যাডমিনের ইমেইল + শক্ত পাসওয়ার্ড)। Email/Password প্রোভাইডার চালু থাকতে হবে।
2. সেই ইউজারের UID কপি করে Realtime Database-এ `admins/<UID>` = `true`।
3. `app_settings/admin_pin` node **ডিলিট করুন** (পুরোনো PIN প্রকাশ্য ছিল)।
4. Cloudflare Worker `etour-push` বন্ধ/ডিলিট করুন এবং যে key (`ayKyy...`) APK-তে ছিল সেটা বাতিল (rotate) করুন; সেটা এখন ফাঁস ধরে নিন।
5. নতুন release keystore + GitHub Secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (ইউজার অ্যাপের মতোই; চাইলে একই keystore, তবে আলাদা রাখা ভালো)।
6. ইউজার অ্যাপের `database.rules.json` ডিপ্লয় (এই অ্যাপের জন্য `admins`, `tournament_private`, `match_submissions`, `admin_audit` নোড সেখানেই আছে)।
7. নতুন ইউজার-অ্যাপ APK বিল্ড হলে workflow Summary-র SHA-256 কপি করে এখানে Force Update-এর SHA-256 ঘরে বসান।

## যাচাই হয়নি
Android build ও Firebase Rules এখানে চালানো যায়নি; প্রথমে টেস্ট ফোনে চালান। Rules ডিপ্লয়ের পর অ্যাডমিন লগইন কাজ না করলে `admins/<UID>` ঠিক আছে কিনা দেখুন।

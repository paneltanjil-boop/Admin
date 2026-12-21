ETOUR Admin Notification Fix — Status

এই ZIP-এ Admin-main (4) এর নতুন ফিচারগুলো রেখে Notification অংশ সংশোধন করা হয়েছে।

যে পার্থক্যটি শনাক্ত হয়েছে:
- Admin-main (3)-এর notifyUser() Realtime Database-এ notifications/{uid} তে লেখা এবং Cloudflare Worker-এ POST—দুই কাজ করত।
- Admin-main (4)-এ Cloudflare Worker কল বাদ; এটি শুধু notifications/{uid}/{nid} তে লেখে।
- User App-এর index.js-এ exports.pushOnNotification onValueCreated('/notifications/{uid}/{nid}') আছে, যা OneSignal পাঠায়।
- User App-এর firebase.json functions source হিসেবে "functions" ফোল্ডার নির্ধারণ করেছে; কিন্তু পাঠানো ZIP-এ index.js ও package.json root-এ ছিল। তাই Functions deploy path-ও ঠিক না করলে Push trigger চলবে না।

Admin-side পরিবর্তন:
- notifyUser() এখন UID validate করে, notification payload লিখে এবং database write failure caller-কে জানায়।
- Manual broadcast/tournament notification সব recipient write await করে; error হলে success দেখায় না।
- পুরোনো APK-তে থাকা hard-coded Cloudflare admin key পুনরায় যোগ করা হয়নি, কারণ client APK-তে secret রাখা নিরাপদ নয়।

গুরুত্বপূর্ণ:
এই ZIP শুধু Admin source patch। এটি APK নয়। ফোনে Push চালু হতে Firebase Functions সঠিক functions/ ফোল্ডারে রেখে deploy করতে হবে এবং ONESIGNAL_REST_API_KEY ও PUSH_ID_SALT secrets সেট থাকতে হবে। Deploy ও live device test ছাড়া 100% কাজ করছে বলা যাবে না।

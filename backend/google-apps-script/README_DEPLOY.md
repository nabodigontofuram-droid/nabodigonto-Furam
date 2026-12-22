# নবদিগন্ত ফোরাম — Google Sheets + Apps Script ডিপ্লয় গাইড

## ১. Google Sheets ও Apps Script সেটআপ
1. একটি নতুন **Google Sheet** তৈরি করুন (যেমন: `Nabodigonto Forum Ledger`)।
2. মেনু থেকে **Extensions → Apps Script** খুলুন।
3. ডিফল্ট `Code.gs` মুছে `backend/google-apps-script/Code.gs`-এর সম্পূর্ণ কোড পেস্ট করুন।
4. Project Settings থেকে **"Show appsscript.json manifest file"** চালু করে `backend/google-apps-script/appsscript.json`-এর কোড বসান।
5. সংরক্ষণ (`Ctrl+S`) করুন এবং Google Sheet রিফ্রেশ করুন।

## ২. শীট তৈরি ও সদস্য সিঙ্ক
1. Google Sheet-এ নতুন **Nabodigonto** মেনু দেখা যাবে।
2. **Nabodigonto → Initialize / Repair Sheets** চালান।
   - এতে `00_Users`, `01_Members`, `02_Monthly_Deposit`, `03_Main_Fund`, `04_Expenses`, `05_Settings` (সেল **`B5`**-এ সক্রিয় বছর), `06_Audit_Log`, `07_Notices` তৈরি হবে।
3. **Nabodigonto → Sync Members from Drive Folder** চালান (ফোল্ডার আইডি: `1DCQVtAf2c4W0gTiwSoxkuKbPd83C2GMB`, ফাইলের নাম প্যাটার্ন: `NF-004_Name_ফর্ম.pdf`)।
4. `00_Users` শীটে অ্যাডমিন সদস্যের `role` কলামে `ADMIN` লিখুন।
5. **Nabodigonto → Generate Missing PINs (PIN_Handout)** চালান।
   - **সতর্কতা:** সদস্যদের ৬ সংখ্যার পিন জানিয়ে দেওয়ার পরপরই **`PIN_Handout`** শীটটি মুছে ফেলুন!

## ৩. Web App হিসেবে ডিপ্লয়
1. Apps Script-এ **Deploy → New deployment → Web app** নির্বাচন করুন।
2. **Execute as:** `Me`
3. **Who has access:** `Anyone`
4. **Deploy** ক্লিক করে প্রাপ্ত Web App URL-টি কপি করুন।
   - বর্তমান প্রি-কনফিগার করা লাইভ URL:
     `https://script.google.com/macros/s/AKfycbxMJVA0vC9teCvS3HVL5dPpn7vlfhCH5WgYys05e-Gp7YYpQvxPTLUyO1vCKBRFA-9Rsg/exec`
5. Android অ্যাপটি এই লাইভ URL-এর সাথে আগে থেকেই যুক্ত (`AppConfig.WEB_APP_URL`), এবং প্রয়োজনে লগইন স্ক্রিনের উপরের **সার্ভার সেটিংস (⚙️)** আইকনে গিয়ে URL পরিবর্তন বা সংযোগ পরীক্ষা করতে পারবেন।

## ৪. নিরাপত্তা বৈশিষ্ট্য
- **API Actions:** `login`, `logout`, `getDashboard`, `adminMarkPaid`, `adminAddExpense`, `adminSetExpenseStatus`, `adminAddNotice`।
- **SHA-256 salted PIN hashing** (`ScriptProperties`-এ সুরক্ষিত Pepper + প্রতি সদস্যে আলাদা Salt)।
- **Brute-force protection:** পরপর ৫ বার ভুল পিন দিলে ১৫ মিনিট লক।
- **Session token:** `CacheService`-এ ৬ ঘণ্টা মেয়াদি টোকেন।
- **Role-based access control:** অ্যাডমিন কাজ ও সদস্যদের ফোন/ফর্ম লিংক শুধু `ADMIN` রোলের জন্য উন্মুক্ত।
- **Audit log:** সব লগইন, জমা, খরচ, নোটিশ ও মেনু কাজ `06_Audit_Log`-এ রেকর্ড হয়।

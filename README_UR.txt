JARVIS AI ANDROID PROJECT

Yeh project ek basic Android voice assistant hai.

FEATURES
- Mic button dabakar Urdu speech recognition
- Jarvis ka jawab Text-to-Speech se
- Basic commands: salam/hello, time/waqt, YouTube kholo, Settings kholo
- Android 12 aur newer phones ke liye source project

IMPORTANT LIMITATIONS
- Yeh abhi full AI chatbot nahi hai; online AI API connect nahi ki gayi.
- "Hey Jarvis" wake-word background listening abhi included nahi hai.
- Phone lock hone par always-on listening included nahi hai.
- Mic button dabane par hi listening start hoti hai.
- Speech recognition ke liye phone mein Google/Android speech service aur internet ki zaroorat ho sakti hai.

APK BUILD KARNE KA ASAN TAREEQA
1. ZIP extract karein.
2. Extracted folder ke andar wali files/folders GitHub repository ke ROOT mein upload karein.
   ZIP file ko sirf repository mein upload karna kaafi nahi hai.
3. GitHub mein Actions tab kholein.
4. "Build Jarvis AI APK" workflow select karein.
5. "Run workflow" dabayein.
6. Build successful ho to workflow run ke neeche Artifacts mein JarvisAI-debug-APK download karein.
7. ZIP artifact extract karke APK Android phone mein install karein.

JAVA TARGET
Java 17 aur Kotlin JVM target 17 set hain, isliye pehle wala
Java 1.8 vs Kotlin 17 mismatch fix hai.

PACKAGE: com.example.jarvisai
MIN ANDROID: Android 6.0 (API 23)
TARGET SDK: 35

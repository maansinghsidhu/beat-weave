# गोपनीयता नीति — BeatWeave

**प्रभावी तिथि:** 27 दिसंबर 2026  
**डेवलपर:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**ऐप्लिकेशन:** BeatWeave (`com.northfield.beatweave`)  
**सहायता संपर्क:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. ऑफ़लाइन-प्रथम आर्किटेक्चर और कोई अनिवार्य खाता नहीं
BeatWeave डिफ़ॉल्ट रूप से **100% ऑफ़लाइन** काम करने के लिए बनाया गया है। आपके उपन्यास, Save-the-Cat बीट कार्ड, चरित्र संबंध ग्राफ़, वर्ड-स्प्रिंट टाइमर और लेखन स्ट्रीक आपके डिवाइस पर स्थानीय Room SQLite डेटाबेस और Jetpack DataStore में सुरक्षित रहते हैं। BeatWeave में **कोई अनिवार्य साइन-अप नहीं** है और **कोई तृतीय-पक्ष विज्ञापन नहीं** दिखाया जाता है।

## 2. अनुमति नीति
BeatWeave **कोई संवेदनशील रनटाइम अनुमति** (लोकेशन, माइक्रोफ़ोन, संपर्क या स्थायी स्टोरेज अनुमति नहीं) नहीं मांगता। जब आप हस्तलिखित इंडेक्स कार्ड स्कैन करते हैं या फ़ाइल आयात/निर्यात करते हैं, तो BeatWeave Android के बिना-अनुमति सिस्टम Photo Picker (`PickVisualMedia`) और Storage Access Framework (`OpenDocument` / `FileProvider`) का उपयोग करता है, जिससे केवल आपके द्वारा चुनी गई फ़ाइल या छवि ही पढ़ी जाती है।

## 3. वैकल्पिक Google साइन-इन और क्लाउड सिंक (Pro)
यदि आप **Studio Vault** में वैकल्पिक रूप से Google से साइन इन करते हैं, तो BeatWeave आपके खाते को प्रमाणित करने के लिए Google Credential Manager और Firebase Authentication (Identity Platform टेनेंट `beat-weave-kc2dx`) का उपयोग करता है और आपके कहानी रिकॉर्ड (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, प्राथमिकताएँ और AI ऑडिट सारांश) को आपके निजी पथ `/users/{uid}/` के अंतर्गत Cloud Firestore डेटाबेस (`beat-weave`) में सिंक करता है। आप किसी भी समय साइन आउट कर सकते हैं या ऑफ़लाइन जारी रख सकते हैं।

## 4. वैकल्पिक Gemini 2.5 Flash निरंतरता ऑडिटर (Pro)
जब आप स्पष्ट रूप से **Run Beat-Gap Audit** या **Scan Index Card** चुनते हैं, तो BeatWeave केवल निरंतरता विश्लेषण या कार्ड ट्रांसक्रिप्शन लौटाने के लिए आपका बीट-शीट JSON या चयनित छवि Google के Firebase AI Logic (`gemini-2.5-flash`) को भेजता है। ऑफ़लाइन होने पर ऐप डिवाइस पर ही स्थानीय विश्लेषण चलाता है।

## 5. Google Play बिलिंग
वैकल्पिक सदस्यताएँ (`beatweave_pro_monthly`, `beatweave_pro_yearly`) और आजीवन अनलॉक (`beatweave_pro_lifetime`) विशेष रूप से Google Play Billing द्वारा संसाधित किए जाते हैं। Northfield Software LTD कभी भी आपके भुगतान कार्ड का विवरण प्राप्त या संग्रहीत नहीं करता है।

## 6. डेटा प्रतिधारण और विलोपन
स्थानीय कहानी डेटा तब तक आपके डिवाइस पर रहता है जब तक आप प्रोजेक्ट हटाते नहीं या ऐप अनइंस्टॉल नहीं करते। वैकल्पिक क्लाउड-सिंक किए गए Firestore रिकॉर्ड हटाने का अनुरोध करने के लिए `maanindersinghsidhu@gmail.com` पर संपर्क करें।

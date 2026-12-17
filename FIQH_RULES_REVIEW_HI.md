# Noor-A-Zakat v4.0.3 — Sunni Hanafi Fiqh Audit / Mufti Review

**Maqsad:** Yeh file code mein maujood calculation assumptions ka transparent snapshot hai. Yeh fatwa nahi, aur kisi individual ke liye hukm issue nahi karti. Production religious release se pehle qualified Sunni Hanafi Mufti / Dar-ul-Ifta ko yeh poori checklist dikhayein. Source links research ke liye hain; Mufti ki tasdeeq ka substitute nahi.

## A. Research-based age / Baligh decision in app

- WebView mein age alone ab automatic block condition nahi. User ka selected `BALIGH` / `NABALIGH` status hi onboarding aur calculator dono ko control karta hai.
- `NABALIGH` par jewellery, assets aur debts entry panels hide hote hain; Kotlin engine bhi `NABALIGH` status ko highest-priority branch ke taur par handle karta hai aur Zakat `0` deta hai.
- `BALIGH` selected ho to age 12 apne aap block nahi karti. Age field par fiqhi explanation show hoti hai. App gender ya signs record nahi karti, isliye user ko status carefully select karna aur doubt mein Mufti se poochhna chahiye.
- Dawat-e-Islami published answer, *Fatawa Razawiyyah* 19/630 ka hawala dete hue, boys ke liye 12 Hijri years se pehle aur girls ke liye 9 Hijri years se pehle puberty na hone, 15 Hijri years par definite puberty, aur beech ke arse mein Shar'i signs ke zariye puberty establish hone ka zikr karta hai.

Reference: https://www.dawateislami.net/bookslibrary/ur/islami-aqaid-o-masail/page-6 (question “Bacha aur bachchi kab Baligh hote hain?”, answer cites Fatawa Razawiyyah 19/630).

## B. Current engine rules — do not silently change

| Area | Current source-code behaviour | Mufti se poochhne wala sawal |
|---|---|---|
| Aql / Baligh | `ownerStatus=NABALIGH` => Zakat 0; selected `BALIGH` => continue | Aqil condition aur minor ke owned wealth ke exact hukm ki wording/conditions confirm karein. |
| Hawl | Default `QAMRI_354`; `INCOMPLETE` => Zakat 0 | Exact hawl start/end, Nisab ke beech girne/waapas aane aur year-end conditions verify karein. |
| Solar year option | Optional `SHAMSI_365`; UI always selects display rate 2.5775%; engine also has exact 365/354 formula but is not selected by UI | Kya solar option rakhna chahiye? Hanafi calculation aur rate presentation Mufti approve karein. Lunar rate 2.5% default hai. |
| Gold-only Nisab | Sirf net gold ho to pure gold >= 87.48g (7.5 Shar'i tola) | Gold-only condition aur exact current local value/weight standard confirm karein. |
| Silver / mixed Nisab | Gold ke alawa silver, cash ya dusra zakatable maal ho to net wealth silver Nisab value (612.36g = 52.5 Shar'i tola) se compare hoti hai | Gold + silver + cash + trade goods ko combine karne ke tafseeli Hanafi rules aur fuqara ke haq mein nisab selection confirm karein. Current code simplified mixed branch use karta hai. |
| Zakat rate | 2.5% lunar; solar display option 2.5775% | 2.5775% display approximation versus exact 365/354 formula approve karein. |
| Jewellery | Gold/silver weight se entered stone/lac weight subtract; entered carat/purity se pure metal; diamonds/pearls `DIAMOND_EXEMPT` value zero | Jewellery ownership, istemal, gift, trade-intent gems aur stones ki qeemat/weight ka exact treatment verify karein. Code diamond/pearls ko trade intent ke bawajood exempt category mein zero karta hai. |
| Assets included | `CASH_BANK`, `BC_SAVED`, `SHOP_STOCK`, `RAW_MATERIAL`, `PLOT_TRADING`, `UDHAR_QAWI` zakatable; ownership % apply | Committee/BC, FD, raw materials, trading plot niyyat, strong receivables/udhar ki timing aur recovery conditions verify karein. |
| Personal-use assets | Other asset types (home, personal vehicle, tools/machinery) exempt in engine | Personal and business mixed-use assets ke edge cases verify karein. |
| Debt deduction | `SHORT_TERM` full entered amount subtract; `LONG_EMI` entered monthly EMI × 12; engine has `EXEMPT_PROPERTY_LOAN` => zero, but current UI does not expose that option | Kaunsa debt الحال/fori wajib-ul-ada hai? Future instalments, principal vs interest, mortgage/property finance aur Ijarah treatment confirm karein. |
| Debt priority | Debt first reduces other zakatable assets/cash-business, then silver value, then gold value | Kya ye allocation order is app ke all scenarios ke liye accurate hai? |
| Ownership | Asset amount × entered ownership percentage | Joint bank accounts, partnership/trade stock and spouse/family ownership rules verify karein. |
| Hawl / ledger | Khata payment history is grouped by Hijri calendar year, but does not calculate personal Hawl date | User ka due date personal Hawl anniversary se alag track karna chahiye? Calendar-year bucket sirf payment history grouping hai. |

## C. 12-month EMI deduction — important open review

Current implementation `LONG_EMI` mein user-entered one-month EMI ko `12` se multiply karke debt deduct karti hai. Code principal/interest breakup, payment due dates, arrears, Ijarah/rent, balloon payment, or restructured debt distinguish nahi karta.

Some Hanafi Darul Ifta guidance describes deduction of the next 12 Islamic/lunar months' due instalments for a long-term debt; that is not enough to make a universal rule for every loan product. Mufti se yeh specifically likhwa kar lein:

1. Deduction mein sirf principal hissa aayega ya kisi contract mein due amount ka aur hissa bhi?
2. 12 months Qamri count honge ya financial/Gregorian months?
3. Sirf next 12 instalments due on calculation date, ya current arrears plus 12 months?
4. Ijarah, home finance, vehicle loan, credit card, supplier credit aur interest-bearing contract alag kaise classify honge?
5. Property loan ko zero-deduction/exempt category banana is app ke liye theek hai ya nahi?

Research starting point: https://www.daruliftaahlesunnat.net/ and https://islamqa.org/hanafi/seekersguidance-hanafi/ (verify the exact fatwa and applicability with the user's chosen Sunni Hanafi Mufti before changing code).

## D. References used in preliminary research

- Dawat-e-Islami, *Faizan-e-Zakat / Blessings of Zakah*: conditions of Zakat, Nisab, hawl, debts and jewellery; https://data2.dawateislami.net/Data/Books/Download/en/pdf/2019/325-1.pdf (preliminary reading; verify page references in the chosen edition).
- Dawat-e-Islami, *Bahar-e-Shariat, Hissa 5*: https://www.dawateislami.net/bookslibrary/ur/bahar-e-shariat-hissa-5
- Dawat-e-Islami, *Fatawa Razawiyyah, Jild 19* / puberty discussion cited as 19/630; page 6 Q&A above reproduces the specific reference.
- Dārul Iftā Nuʿmāniyyah, “Zakāt when having long-term debt”, question 2025/011 (answered 11 March 2025): https://assets.ctfassets.net/2j8185yz4ap2/2FDs6lcQL955US50o4rE4y/a1d5916e852251fe766ee8da7bf3a35e/2025_011_Zak%C3%84_t_when_having_long-term_debt.pdf (the answer discusses next 12 Islamic/lunar months and excludes interest from capital debt, but separately states that this is not the Ijarah rule).

## E. Release boundary

No Nisab, Hawl, debt, jewellery, receivable or other fiqh calculation branch was changed in v4.0.3. Only the selected Baligh/Nabaligh UI gate was unified because the previous UI and engine disagreed. The rest remains visible for Mufti audit above.

# Aliyman Ofisyèl Application ID ak Pake Kòd Plaspam (`com.zoutiw.plaspam`)

Plan sa a defini etap presi pou elimine dezakò ki genyen ant idantifyan ofisyèl aplikasyon an (`com.zoutiw.plaspam`) ak pake kòd sous yo (`com.plaspam`), nan objektif pou sekirize Play Store, Firebase, Manifès la, `FileProvider`, ak règ R8/ProGuard san chanje okenn eleman nan koòdone itilizatè a (UI) ni koze okenn regresyon.

### Desizyon Itilizatè a Konfime

> [!IMPORTANT]
> Tout desizyon prensipal yo deja valide nan etap klarifikasyon an; ekzekisyon an ap swiv chwa sa yo egzakteman:

- **Idantifyan Ofisyèl (Application ID)**: Kenbe `com.zoutiw.plaspam` kòm sèl idantifyan ofisyèl Plaspam pou Google Play Store ak Firebase.
- **Pwofondè Migrasyon an**: Migre tout pake kòd Kotlin yo (`package`), `namespace` Gradle la, antre Manifès yo, ak règ ProGuard/R8 yo soti nan `com.plaspam` pou ale nan `com.zoutiw.plaspam`.
- **Verifikasyon Sèvis ak Lyen yo**: Verifye epi aliyen konfigirasyon Firebase, otorite `FileProvider`, ak paramèt deeplink / intent yo pou yo tout koresponn ak `com.zoutiw.plaspam`.

---

### 1. Apèsi Jeneral ak Objektif

- **Sa Chanjman an Pote**: Inifikasyon konplè ant idantifyan pake kòd la, espas non (namespace) konpilasyon an, ak idantifyan aplikasyon Android la sou `com.zoutiw.plaspam`.
- **Piblik Sib**: Itilizatè Plaspam sou Android (enstòlasyon, pataj fichye, lyen verifikasyon, sèvis Google/Firebase) ak ekip enjenyè ki ap jere piblikasyon Play Store ak vèsyon release yo.
- **Valè Prensipal**: Evite erè rezolisyon klas nan Manifès la, pwoblèm nan règ ProGuard lè w ap konpile yon APK/AAB release, ak konfizyon nan entegrasyon Firebase oswa `FileProvider`.

---

### 2. Eksperyans Itilizatè ak Entegrite Vizyèl

- **Zewo Chanjman nan UI**: Tout ekran, tèm Material 3, tipografi, ikòn, animasyon, ak kouman (layout) ap rete egzakteman menm jan an.
- **Koule Itilizatè ki Pwoteje**:
  - *Pataj Medya & Kamera*: Otorite `FileProvider` ap kontinye jenere URI ki an sekirite sou `com.zoutiw.plaspam.fileprovider` pou pataje foto ak videyo san erè pèmisyon URI.
  - *Paramèt Sistèm ak Pèmisyon*: Redireksyon nan paramèt Android aplikasyon an ap itilize idantifyan pake kòrèk la (`com.zoutiw.plaspam`).
  - *Lyen Verifikasyon ak Pataj*: Lyen wèb ak estrikti deeplink yo ap rete entak, ak verifikasyon nan Manifès pou asire okenn konfli routage pa rive.
- **Prezèvasyon Done Itilizatè**: Non baz done lokal yo, kle preferans yo, fichye sesyon yo, ak koleksyon nwaj Firebase yo ap konsève egzakteman jan yo ye a pou okenn done itilizatè pa pèdi.

---

### 3. Desizyon Achitekti ak Konpwomi

- **Migrasyon Konplè Espas Non an sou `com.zoutiw.plaspam`**
  - *Apwòch Chwazi*: Aliyen `namespace` Gradle la, tout pakè Kotlin yo, Manifès la, ak règ ProGuard yo sou `com.zoutiw.plaspam`.
  - *Poukisa*: Lè `namespace` ak `applicationId` diferan, sa fòse sistèm nan jere de pakè diferan (`R`/`BuildConfig` vs pake runtime) epi sa kraze règ ProGuard oswa referans klas nan Manifès si gen yon sèl erè. Aliyen yo nèt elimine konfizyon sa a pou toujou.
  - *Altènatif ki Pa Chwazi*: Chanje `applicationId` pou mete l sou `com.plaspam` — nou pa chwazi sa paske Play Store ak konfigirasyon Firebase ki deja pwovizyone a deja mare sou `com.zoutiw.plaspam`.
- **Prezèvasyon Kontra Done ak Nwaj**
  - *Apwòch Chwazi*: Kenbe tout non baz done lokal, preferans lokal, ak chemen Firestore yo san chanjman pandan chanjman non pakè Kotlin yo.
  - *Poukisa*: Chanje non fichye baz done oswa kle preferans ta efase sesyon ak bouyon itilizatè yo; separe idantite pakè kòd la ak kle depo yo garanti zewo regresyon.

---

### 4. Achitekti Aliyman ak Plan Ekzekisyon Etap pa Etap

```text
┌───────────────────────────────────────────────────────────────────────────┐
│                IDANTIFYAN OFISYÈL : com.zoutiw.plaspam                    │
└───────────────────────────────────────────────────────────────────────────┘
         │                      │                      │
         ▼                      ▼                      ▼
┌─────────────────┐   ┌───────────────────┐   ┌─────────────────────────────┐
│ Konfig & Bati   │   │ Kòd Sous & Tès    │   │ Sèvis Nwaj & Sistèm         │
│ ─────────────── │   │ ───────────────── │   │ ─────────────────────────── │
│ • applicationId │   │ • Pake Kotlin     │   │ • Konfigirasyon Firebase    │
│ • namespace     │   │ • Enpòtasyon & R  │   │ • Otorite FileProvider      │
│ • Manifès App   │   │ • BuildConfig     │   │ • Intent Paramèt & Deeplink │
│ • Règ ProGuard  │   │ • Suite Tès Inite │   │ • Kontra Baz Done Konsève   │
└─────────────────┘   └───────────────────┘   └─────────────────────────────┘
```

#### Etap 1 — Aliyen Konfigirasyon Bati a, Manifès la, ak Règ ProGuard yo
- Mete `namespace` nan konfigirasyon Gradle modil prensipal la sou `com.zoutiw.plaspam` pou l matche egzakteman ak `applicationId`.
- Mete ajou antre `application` ak `activity` nan Manifès Android la pou yo refere a klas ki nan `com.zoutiw.plaspam`.
- Mizajou tout règ R8 / ProGuard ki vize modèl done ak klas aplikasyon an pou yo pwoteje `com.zoutiw.plaspam.**` olye de `com.plaspam.**`, pou evite nenpòt pann nan bati release yo.

#### Etap 2 — Migrasyon Pake Kòd Sous Kotlin yo San Regresyon
- Deplase estrikti pake sous prensipal la ak tout pake enpòtasyon yo soti nan `com.plaspam.*` pou ale nan `com.zoutiw.plaspam.*`.
- Verifye tout referans a `R`, `BuildConfig`, refleksyon klas, oswa anotasyon KSP/Room ak Compose konpile pwòp sou nouvo espas non an.
- Konfime tout non baz done lokal, kle preferans, resous XML, ak idantifyan tèks/tès yo rete entak.

#### Etap 3 — Verifikasyon & Aliyman Firebase, `FileProvider`, ak Deeplink yo
- Valide konfigirasyon Firebase la (`package_name`, `project_id`, kle kliyan Android) pou konfime li kòresponn 100% ak `com.zoutiw.plaspam`.
- Verifye otorite `FileProvider` nan Manifès la ak tout apèl `FileProvider.getUriForFile` ak `Intent` paramèt sistèm nan kòd la pou asire yo rezoud sou `com.zoutiw.plaspam` ak `com.zoutiw.plaspam.fileprovider`.
- Kontwole konfigirasyon `intent-filter` ak lyen wèb/deeplink aplikasyon an pou asire pa gen okenn antre ki mare ak ansyen espas non an.

#### Etap 4 — Migrasyon Tès yo ak Verifikasyon Konplè Konpilasyon an
- Migre tout pakè tès inite ak tès Robolectric yo sou `com.zoutiw.plaspam` epi verifye tout enpòtasyon yo ak tès estabilite yo.
- Egzekite konpilasyon konplè pwojè a (ki gen ladan KSP/Room ak resous) ak tout suite tès inite yo pou konfime zewo erè ak zewo regresyon.

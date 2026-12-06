# Plan Enplemantasyon: Videyo Pòtrè Otomatik sou Estati & Post Tèks ak Background Koulè

## 1. Objektif ak Kontèks
Korije epi finalize sistèm piblikasyon an pou:
- **Videyo nan fòma pòtrè (Portrait 9:16)** ki sòti nan kamera oswa galri detekte otomatikman epi pibliye **nan Estati sèlman** san pèdi done lè fenèt piblikasyon an fèmen.
- **Post Tèks (avèk oswa san background koulè `StudioBgGradientPresets`)** pibliye korèkteman epi afiche nan **Feed la** avèk gwo kat koulè background yo te chwazi a, menm polis (`Sans`, `Serif`, `Mono`, `Italic`, `Kursiv`) ak menm aliyman tèks la (`Center`, `Start`, `End`), plis emojis 3D inline.
- **Senkronizasyon Post Tèks nan Estati**: Lè opsyon pataje nan Estati aktive pou yon post tèks, Estati a resevwa menm koulè background, polis, ak aliyman tèks la (san eseye chaje kòd background lan tankou yon imaj URL).

---

## 2. Kòz Pwoblèm ki Idantifye yo & Solisyon Teknik

### A. Senkronizasyon `GwowRepository` ak Kourutin Piblikasyon Estati
- **Pwoblèm**:
  1. Nan `MainActivity.kt`, aplikasyon an te kreye `GwowRepository(activity.applicationContext)` olye li itilize singleton `GwowRepository.getInstance(activity.applicationContext)`. Piske `statusesFlow` se yon `StateFlow` nan memwa sou enstans lan, nenpòt apèl `GwowRepository.getInstance(context).postUsefulIdea(...)` nan `PostComposer.kt` te voye videyo pòtrè a sou yon lòt enstans ke ekran Estati a pa t ap obsève.
  2. Nan `PostComposer.kt`, `coroutineScope.launch { ... }` te lanse sou scope `CreatePostBottomSheet` la jis anvan `onDismiss()`. Lè modal la fèmen, scope la te anile anvan `postUsefulIdea` fini.
- **Solisyon**:
  - Itilize `GwowRepository.getInstance(activity.applicationContext)` nan `MainActivity.kt` pou tout ekran yo pataje menm enstans repository a.
  - Egzekite `postUsefulIdea(...)` sou scope entèn repository a (oswa tann li fini anvan `onDismiss()`) epi pèsiste URI lokal (`content://`) pou videyo pòtrè yo pou yo jwe san erè nan `StatusTikTokFeedScreen`.

### B. Deteksyon & Piblikasyon Otomatik Videyo Pòtrè sou Estati Sèlman
- **Pwoblèm**:
  - Deteksyon dimansyon videyo (`detectVideoOrientation`) ka echwe si URI videyo a gen fragman `#t=start,end` oswa metadata wotasyon 90°/270° sou sèten aparèy.
- **Solisyon**:
  - Amelyore `detectVideoOrientation` nan `PostComposer.kt` pou li netwaye fragman `#` yo anvan li li metadata videyo a, epi verifye tou de `METADATA_KEY_VIDEO_ROTATION` ak rapò `width / height` (si `effectiveHeight > effectiveWidth`, li make kòm videyo pòtrè).
  - Lè `isPortraitVideo == true`:
    - Afiche badj klè nan Studio Piblikasyon an (`📱 Videyo Pòtrè • Pibliye nan Estati Otomatikman`).
    - Pa rann tit obligatwa pou videyo pòtrè ki prale nan Estati (si itilizatè a pa mete tit, itilize tèks li ekri a oswa yon tit pa defo).
    - Lè itilizatè a peze **Pibliye**, anrejistre videyo a (ak kouvèti pèsonalize `#thumb=` ak `#t=` si li te koupe l) dirèkteman nan `statusesFlow` via `postUsefulIdea(...)` epi pa ajoute l nan Feed la.

### C. Post Tèks ak Background Koulè nan Feed la (`PostComposer.kt` & `PostCard.kt`)
- **Pwoblèm**:
  - `PostComposer.kt` te sèlman voye `BG_PRESET_${activePreset.id}` san enfòmasyon sou polis (`currentFontIndex`) ak aliyman (`currentTextAlignIndex`), epi `PostCard.kt` te inyore `BG_PRESET_` nèt (li te afiche tèks la sou fon blan avèk tit `"Ti Panse Enstriktif"` anlè l).
- **Solisyon**:
  - Kodifye metadata stil post tèks la nan `mediaUrl` lè gen background koulè oswa stil tèks pèsonalize:
    - Fòma: `BG_PRESET_<presetId>#font=<fontIndex>&align=<alignIndex>` (oswa `TEXT_STYLE#font=<fontIndex>&align=<alignIndex>` pou tèks san background koulè).
  - Nan `PostComposer.kt`:
    - Pou post tèks nòmal oswa ak background, si itilizatè a pa t antre yon tit separe, pa fòse tit jenerik `"Ti Panse Enstriktif"` ki repete oswa kouvri mesaj la.
  - Nan `PostCard.kt`:
    - Detekte `BG_PRESET_<id>` epi jwenn preset korespondan an nan `StudioBgGradientPresets`.
    - Rann gwo kat koulè 3D/gradyan an (avèk `Brush.linearGradient(preset.colors)`, kwen wonn, lonbraj, menm `FontFamily`, `FontStyle`, `TextAlign`, ak `Inline3DEmojiText`) egzakteman jan itilizatè a te kreye l nan Studio Piblikasyon an.
    - Pou post tèks san background koulè, respekte polis ak aliyman itilizatè a te chwazi a epi evite afiche tit doublon si tit la se menm ak tèks la oswa `"Ti Panse Enstriktif"`.

### D. Senkronizasyon Post Tèks ak Background nan Estati (`StatusTikTokFeedScreen.kt`)
- **Pwoblèm**:
  - Lè yon post tèks ak `BG_PRESET_...` te pataje nan Estati, `StatusTikTokFeedScreen.kt` te konsidere `stat.mediaUrl` kòm yon foto epi te eseye chaje `"BG_PRESET_1"` nan `AsyncImage`.
- **Solisyon**:
  - Nan `PostComposer.kt`, lè `postToStatus` aktive sou yon post tèks, pase `backgroundGradientIndex` korespondan ak koulè background lan, `fontStyleIndex = currentFontIndex`, `textAlignIndex = currentTextAlignIndex`, ak `mediaUrl = null` (oswa kenbe preset koulè egzak la).
  - Nan `StatusTikTokFeedScreen.kt`, asire ke si `stat.mediaUrl` kòmanse ak `BG_PRESET_` oswa `TEXT_STYLE`, li pa chaje `AsyncImage` kòm imaj men li aplike gradyan background lan, polis la (ki enkli `Italic` ak `Kursiv`), ak aliyman tèks la.

---

## 3. Fichye ki Pral Modifye
1. `/app/src/main/java/com/gwowapp/MainActivity.kt` — Itilize `GwowRepository.getInstance(activity.applicationContext)` pou senkronize `statusesFlow` ak `postsFlow` atravè tout aplikasyon an.
2. `/app/src/main/java/com/gwowapp/data/repository/GwowRepository.kt` — Pèsiste URI videyo lokal nan `postUsefulIdea` epi asire kreyasyon Estati a fèt sou scope repository a san pèdi done.
3. `/app/src/main/java/com/gwowapp/ui/components/PostComposer.kt` — Fiabilize `detectVideoOrientation`, pibliye videyo pòtrè otomatikman nan Estati sèlman, epi kodifye tout `StudioBgGradientPresets`, polis (`currentFontIndex`), ak aliyman (`currentTextAlignIndex`) pou post tèks yo (nan Feed ak nan Estati).
4. `/app/src/main/java/com/gwowapp/ui/components/PostCard.kt` — Rann kat post tèks yo avèk background koulè (`StudioBgGradientPresets`), polis, ak aliyman tèks la nan Feed la.
5. `/app/src/main/java/com/gwowapp/ui/screens/StatusTikTokFeedScreen.kt` — Sipòte tout 5 estil polis yo ak preset koulè yo pou post tèks ki pataje nan Estati.

---

## 4. Verifikasyon
- Konpile pwojè a avèk `compile_applet` pou verifye pa gen okenn erè konpilasyon oswa referans kase.
- Verifye koule videyo pòtrè -> Estati sèlman, ak post tèks (avèk tout 15 background koulè, 5 polis, ak 3 aliyman) -> Feed + Estati.

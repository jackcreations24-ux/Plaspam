# Plan Konplè : Netwayaj Ba Aksyon Live & Sistèm Battle ant 2 Co-Host ak Host Òganizatè + 3 Jij

Plan sa a defini mizajou estratejik pou **Live Studio Room** nan **GwowApp** : retire doublon bouton envite co-host la nan ba aksyon anba a, afiche bouton **Battle (PK)** la sèlman lè gen omwen yon co-host aktif sou sèn nan, epi kreye nouvo mòd **Battle ant 2 Co-Host** kote Host prensipal la aji kòm **Òganizatè (Moderator)** epi li ka chwazi jiska **3 Jij (Judges)** pou bay nòt anplis kado piblik yo.

## User Review & Critical Decisions

> [!IMPORTANT]
> **Konfimasyon sou Règ ak Repons ou yo :**
> 1. **Retire Doublon Envite Co-Host (`live_action_guests_button`)** : Bouton envite co-host ki te adwat zòn antre kòmantè a ap retire nèt paske ba kòmantè a genyen deja bouton dinamik **Invite Co-Host / Send** la lè chan tèks la vid.
> 2. **Afichaj Kondisyonèl Bouton Battle (`live_action_pk_button`)** : Bouton Battle la ap parèt **sèlman si gen 1 oswa plis co-host** (`guests.isNotEmpty()`). Si pa gen okenn co-host sou sèn nan, bouton an kache.
> 3. **Mòd Battle selon Kantite Co-Host** :
>    - **1 Co-Host sou sèn nan** : Host la ka lanse yon Battle dirèk (Host vs Co-Host) oswa configure battle la.
>    - **2 oswa plis Co-Host sou sèn nan** : Host la ka chwazi **2 Co-Host** pou yo antre an fas-a-fas nan yon Battle. Host la pran wòl **Òganizatè (Òganizatè Battle)** epi li ka chwazi jiska **3 Jij** pami lòt co-host ak espektatè VIP ki nan sal la.
> 4. **Kalkil Rezilta & Gayan Battle la** : **Nòt Jij yo (0–10 oswa pwen jij)** konbine avèk **pwen Kado Piblik (Gifts)** espektatè yo voye pou chak nan 2 co-host yo pou detèmine ba pwogresyon PK a ak gayan final la.
> 5. **Dispozisyon Sèn nan (Stage Layout)** :
>    - **Anwo (Top)** : Kat/Banyè **Host Òganizatè** a (avèk badj *Òganizatè*, revèy battle la, ak kontwòl modération).
>    - **Nan Mitan (Center Arena)** : **2 Co-Host yo fas-a-fas** (agoch vs adwat) avèk ba PK divize an 2 koulè, pwen total (Kado + Nòt Jij), ak bouton pou piblik/jij vote oswa voye kado.
>    - **Anba Sèn nan (Bottom Judges Row)** : Jiska **3 plas Jij (3 Judges)** aligne anba 2 co-host yo, kote chak jij afiche avatar li, non li, ak nòt li bay pou chak konbatan.

---

## 1. Overview & Core Concept

- **What It Does**: Transfòme eksperyans PK Battle nan GwowApp Live pou pèmèt Host la òganize vrè konpetisyon ant 2 co-host sou sèn nan, ak yon jiri jiska 3 jij plis vòt/kado piblik la, toutpandan l ap senplifye ba aksyon anba a pou elimine bouton an doublon.
- **Target Audience / Persona**: Host kreyatè kontni (òganizatè emisyon live, talan, deba, rap battle, dans), co-host ki sou sèn yo, manm VIP/Jij yo, ak espektatè k ap sipòte konbatan yo ak kado.
- **Key Value**: Bay GwowApp yon sistèm "Live Talent & Arena Battle" pwofesyonèl kote host la ka anime yon match ant 2 envite epi enplike jiska 3 jij ak tout odyans lan nan desizyon gayan an.

---

## 2. User Experience & Visual Design

- **Key User Flows**:
  1. **Ba Aksyon Anba Epire (`LiveBottomActionBar`)**:
     - Agoch: Zòn kòmantè a avèk bouton dinamik **Envite Co-Host** (lè tèks la vid) / **Send** (lè gen tèks).
     - Adwat: Bouton **Battle (`live_action_pk_button`)** parèt **sèlman** lè `guests.size >= 1`. Bouton doublon co-host ki te adwat la retire nèt.
  2. **Lansman & Konfigirasyon Battle (`CoHostBattleSetupSheet`)**:
     - Lè gen **1 sèl co-host** epi itilizatè a klike sou bouton Battle la: Li ka lanse yon battle klasik (Host vs Co-Host) oswa ouvri konfigirasyon an.
     - Lè gen **2 oswa plis co-host** epi Host la klike sou bouton Battle la: Yon **Battle Setup BottomSheet** ouvri kote Host Òganizatè a:
       - Chwazi **Konbatan A (Co-Host 1)** ak **Konbatan B (Co-Host 2)** pami co-host aktif yo.
       - Chwazi **jiska 3 Jij (0 a 3)** pami rès co-host yo ak espektatè VIP ki nan sal la (`supporters` / `guests`).
       - Peze **"Lanse Battle Co-Host"** pou demare match la sou sèn nan.
  3. **Sèn Battle 2 Co-Host + Òganizatè + 3 Jij (`CoHostArenaStage`)**:
     - **Seksyon Anwo (Host Òganizatè)** : Yon bar-header sèn ki prezante Host la kòm **Òganizatè Battle**, avèk avatar li, revèy (timer) match la, ak bouton pou bay nòt / fini battle la.
     - **Seksyon Mitan (2 Co-Host Fas-a-Fas)** : 2 gwo kat videyo kòtakòt (Agoch: Co-Host A an koulè Cyan/Ble, Adwat: Co-Host B an koulè Roz/Oranj), ak ba pwogresyon PK dinamik ki kalkile `Total = Pwen Kado Piblik + Pwen Nòt Jij`.
     - **Seksyon Anba (3 Jij)** : Yon ranje orizontal ak jiska **3 kat Jij** ki montre avatar chak jij, badj `JIJ #1..3`, ak nòt li bay (egzanp `9/10` vs `8/10`), plis yon bouton entèaktif **"Bay Nòt Jij"** pou mete nòt yo ajou an tan reyèl.
- **Visual Identity & Theme**:
  - *Aesthetic Direction*: Broadcast Esports & Talent Show Arena — klè, lizib, san ankadreman lou ki kache videyo a.
  - *Color Palette & Mood*:
    - **Host Òganizatè**: Gold / Amber (`#FFB300`) pou montre otorite modération an.
    - **Co-Host A (Agoch)**: Electric Cyan (`#00E5FF`).
    - **Co-Host B (Adwat)**: Neon Coral / Magenta (`#FF2A85`).
    - **Jij yo (Anba)**: Violet / Silver Glass (`#B388FF`) ak fond glas semi-transparan.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Retire `live_action_guests_button` nan `LiveBottomActionBar`**
  - *Chosen Approach*: Nou retire bouton envite co-host ki te nan ranje bouton aksyon adwat la, epi nou konsève bouton envite co-host ki entegre nan zòn antre kòmantè a (`live_chat_invite_cohost_button`) plis aksè nan meni `More` si nesesè.
  - *Why*: Elimine doublon vizyèl sou menm liy anba a epi libere espas pou bouton kle yo (Battle, Gift, Share, More).
- **Decision 2: Bouton Battle Kondisyonèl (`guests.isNotEmpty()`)**
  - *Chosen Approach*: Bouton `live_action_pk_button` afiche sèlman lè `room.guests.isNotEmpty()`.
  - *Why*: Yon battle mande omwen yon patnè/co-host nan sal la; lè gen 2+ co-host, bouton an ouvri seleksyon 2 co-host + jiska 3 jij yo.
- **Decision 3: Sistèm Pwen Konbine (Nòt Jij + Kado Piblik)**
  - *Chosen Approach*: Chak pwen nòt jij (sou 10 pa jij, ki vo yon bonis pwen ofisyèl tankou `1 nòt = 50 PTS` nan total battle la) ajoute sou pwen kado piblik yo, toutpandan nou afiche detay la klèman (`Kado + Nòt Jij = Total`).
  - *Why*: Bay nòt jij yo yon pwa reyèl nan viktwa a pandan kado piblik espektatè yo kontinye fè diferans lan.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

- **Architecture & Component Diagram**:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         LiveStudioRoomScreen                            │
├─────────────────────────────────────────────────────────────────────────┤
│ 1. LiveRoomCompactHeader (Host Username + Viewers + VIPs + Close)       │
├─────────────────────────────────────────────────────────────────────────┤
│ 2. Stage Arena (Lè Co-Host Battle Aktif):                               │
│    ┌───────────────────────────────────────────────────────────────┐    │
│    │ [ANWO] Host Organizer Banner (Avatar + "Òganizatè" + Timer)   │    │
│    ├───────────────────────────────┬───────────────────────────────┤    │
│    │ [MITAN GOCH]                  │ [MITAN DWAT]                  │    │
│    │ Co-Host Contender A           │ Co-Host Contender B           │    │
│    │ (Pwen Total + Kado + Jij)     │ (Pwen Total + Kado + Jij)     │    │
│    ├───────────────────────────────┴───────────────────────────────┤    │
│    │ [BA PK] Progress Bar Konbine (Kado Piblik + Nòt Jij)          │    │
│    ├───────────────────┬───────────────────────┬───────────────────┤    │
│    │ [ANBA - JIJ 1]    │ [ANBA - JIJ 2]        │ [ANBA - JIJ 3]    │    │
│    │ Avatar + Nòt A/B  │ Avatar + Nòt A/B      │ Avatar + Nòt A/B  │    │
│    └───────────────────┴───────────────────────┴───────────────────┘    │
├─────────────────────────────────────────────────────────────────────────┤
│ 3. LiveBottomActionBar                                                  │
│    • Agoch: Comment Input + [Invite Co-Host (vid) / Send (tèks)]        │
│    • Adwat: [Battle (sèlman si guests >= 1)] [Gift] [Reaction] [Share]  │
└─────────────────────────────────────────────────────────────────────────┘
```

- **Data Model & State (`LiveStreamModels.kt` & `GwowRepository.kt`)**:
  - Nouvo modèl `LiveBattleJudge`:
    - `id: String`, `name: String`, `username: String`, `avatarUrl: String`, `roleLabel: String` ("Co-Host" oswa "VIP")
    - `scoreForA: Int` (0..10), `scoreForB: Int` (0..10), `hasVoted: Boolean`
  - Amelyorasyon `LivePKBattleState`:
    - `isCoHostBattle: Boolean`: `true` lè se 2 co-host k ap goumen epi Host la se Òganizatè.
    - `organizerHostName: String`, `organizerHostUsername: String`, `organizerHostAvatar: String`
    - `contenderAId: String`, `contenderAName: String`, `contenderAAvatar: String`, `giftScoreA: Int`, `judgeBonusA: Int`
    - `contenderBId: String`, `contenderBName: String`, `contenderBAvatar: String`, `giftScoreB: Int`, `judgeBonusB: Int`
    - `judges: List<LiveBattleJudge>` (jiska 3 jij).
    - `hostScore` / `opponentScore` kalkile otomatikman kòm `giftScore + judgeBonus` pou konpatibilite total ak ba PK a.
  - Fonksyon nan `GwowRepository`:
    - `startCoHostBattle(roomId: String, coHostAId: String, coHostBId: String, judgeIds: List<String>)`
    - `submitJudgeScore(roomId: String, judgeId: String, scoreA: Int, scoreB: Int)`
    - `sendLiveGiftToContender(roomId: String, gift: LiveGiftItem, targetContender: Int)` (1 pou Co-Host A, 2 pou Co-Host B).

- **Interactive Component & State Mapping**:
  - `live_action_pk_button` (vizib sèlman si `room.guests.isNotEmpty()`):
    - Si `room.pkBattle.isActive` -> Ouvri panneau kontwòl battle la (bay nòt jij / voye pwen / fini battle).
    - Si `!room.pkBattle.isActive && room.guests.size >= 2` -> Ouvri `CoHostBattleSetupSheet` pou chwazi 2 co-host + jiska 3 jij.
    - Si `!room.pkBattle.isActive && room.guests.size == 1` -> Ouvri `CoHostBattleSetupSheet` (oswa lanse battle ak co-host ki la a + opsyon pou ajoute 1 lòt co-host nan lis atant lan ak jiska 3 jij).

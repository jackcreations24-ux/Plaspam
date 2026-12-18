package com.zoutiw.plaspam.ui.components

import com.zoutiw.plaspam.data.model.User

/**
 * Data payload holding the details of the two battling Co-Hosts and their organizer/judges.
 */
data class BattleVSContenders(
    val contenderA: User,
    val contenderB: User,
    val organizer: User? = null,
    val judgesCount: Int = 0,
    val battleDurationSeconds: Int = 180,
    val battleTitle: String = "BATTLE CO-HOST"
)

/**
 * Self-contained high-energy Lottie JSON vector animation featuring:
 * 1. Expanding shockwave clash rings (Electric Blue & Neon Pink)
 * 2. Rotating dual vortex halos (Imperial Gold & Cyber Violet)
 * 3. Radiant impact lightning spark burst in center
 * 4. Pulsing battle energy core
 * Fully self-contained at 60 FPS without external network dependency.
 */
val BATTLE_VS_LOTTIE_JSON = """
{
  "v": "5.7.4",
  "fr": 60,
  "ip": 0,
  "op": 180,
  "w": 400,
  "h": 400,
  "nm": "BattleVSShockwaveVortex",
  "ddd": 0,
  "assets": [],
  "layers": [
    {
      "ddd": 0,
      "ind": 1,
      "ty": 4,
      "nm": "SparksBurst",
      "sr": 1,
      "ks": {
        "o": {
          "a": 1,
          "k": [
            {"t": 0, "s": [100], "e": [40]},
            {"t": 45, "s": [40], "e": [100]},
            {"t": 90, "s": [100], "e": [30]},
            {"t": 135, "s": [30], "e": [100]},
            {"t": 180, "s": [100]}
          ]
        },
        "r": {
          "a": 1,
          "k": [
            {"t": 0, "s": [0], "e": [360]},
            {"t": 180, "s": [360]}
          ]
        },
        "p": {"a": 0, "k": [200, 200, 0]},
        "a": {"a": 0, "k": [0, 0, 0]},
        "s": {
          "a": 1,
          "k": [
            {"t": 0, "s": [60, 60, 100], "e": [130, 130, 100]},
            {"t": 45, "s": [130, 130, 100], "e": [75, 75, 100]},
            {"t": 90, "s": [75, 75, 100], "e": [140, 140, 100]},
            {"t": 135, "s": [140, 140, 100], "e": [60, 60, 100]},
            {"t": 180, "s": [60, 60, 100]}
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "ty": "sr",
              "p": {"a": 0, "k": [0, 0]},
              "r": {"a": 0, "k": 0},
              "pt": {"a": 0, "k": 4},
              "ir": {"a": 0, "k": 20},
              "is": {"a": 0, "k": 0},
              "or": {"a": 0, "k": 90},
              "os": {"a": 0, "k": 0},
              "sy": 1,
              "nm": "StarBurst"
            },
            {
              "ty": "st",
              "c": {"a": 0, "k": [1, 0.88, 0.15, 1]},
              "o": {"a": 0, "k": 85},
              "w": {"a": 0, "k": 5},
              "lc": 2,
              "lj": 2,
              "nm": "Stroke"
            },
            {
              "ty": "tr",
              "p": {"a": 0, "k": [0, 0]},
              "a": {"a": 0, "k": [0, 0]},
              "s": {"a": 0, "k": [100, 100]},
              "r": {"a": 0, "k": 0},
              "o": {"a": 0, "k": 100}
            }
          ],
          "nm": "BurstGroup"
        }
      ],
      "ip": 0,
      "op": 180,
      "st": 0,
      "bm": 0
    },
    {
      "ddd": 0,
      "ind": 2,
      "ty": 4,
      "nm": "BlueVortexVSRing",
      "sr": 1,
      "ks": {
        "o": {"a": 0, "k": 90},
        "r": {
          "a": 1,
          "k": [
            {"t": 0, "s": [0], "e": [720]},
            {"t": 180, "s": [720]}
          ]
        },
        "p": {"a": 0, "k": [200, 200, 0]},
        "a": {"a": 0, "k": [0, 0, 0]},
        "s": {
          "a": 1,
          "k": [
            {"t": 0, "s": [85, 85, 100], "e": [115, 115, 100]},
            {"t": 90, "s": [115, 115, 100], "e": [85, 85, 100]},
            {"t": 180, "s": [85, 85, 100]}
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "d": 1,
              "ty": "el",
              "s": {"a": 0, "k": [170, 170]},
              "p": {"a": 0, "k": [0, 0]},
              "nm": "Ellipse"
            },
            {
              "ty": "st",
              "c": {"a": 0, "k": [0, 0.9, 1, 1]},
              "o": {"a": 0, "k": 90},
              "w": {"a": 0, "k": 7},
              "lc": 2,
              "lj": 2,
              "d": [
                {"n": "d", "nm": "dash", "v": {"a": 0, "k": 26}},
                {"n": "g", "nm": "gap", "v": {"a": 0, "k": 18}}
              ],
              "nm": "Stroke"
            },
            {
              "ty": "tr",
              "p": {"a": 0, "k": [0, 0]},
              "a": {"a": 0, "k": [0, 0]},
              "s": {"a": 0, "k": [100, 100]},
              "r": {"a": 0, "k": 0},
              "o": {"a": 0, "k": 100}
            }
          ],
          "nm": "BlueRingGroup"
        }
      ],
      "ip": 0,
      "op": 180,
      "st": 0,
      "bm": 0
    },
    {
      "ddd": 0,
      "ind": 3,
      "ty": 4,
      "nm": "PinkVortexVSRing",
      "sr": 1,
      "ks": {
        "o": {"a": 0, "k": 90},
        "r": {
          "a": 1,
          "k": [
            {"t": 0, "s": [360], "e": [-360]},
            {"t": 180, "s": [-360]}
          ]
        },
        "p": {"a": 0, "k": [200, 200, 0]},
        "a": {"a": 0, "k": [0, 0, 0]},
        "s": {
          "a": 1,
          "k": [
            {"t": 0, "s": [115, 115, 100], "e": [85, 85, 100]},
            {"t": 90, "s": [85, 85, 100], "e": [115, 115, 100]},
            {"t": 180, "s": [115, 115, 100]}
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "d": 1,
              "ty": "el",
              "s": {"a": 0, "k": [195, 195]},
              "p": {"a": 0, "k": [0, 0]},
              "nm": "Ellipse"
            },
            {
              "ty": "st",
              "c": {"a": 0, "k": [1, 0.08, 0.58, 1]},
              "o": {"a": 0, "k": 90},
              "w": {"a": 0, "k": 7},
              "lc": 2,
              "lj": 2,
              "d": [
                {"n": "d", "nm": "dash", "v": {"a": 0, "k": 32}},
                {"n": "g", "nm": "gap", "v": {"a": 0, "k": 22}}
              ],
              "nm": "Stroke"
            },
            {
              "ty": "tr",
              "p": {"a": 0, "k": [0, 0]},
              "a": {"a": 0, "k": [0, 0]},
              "s": {"a": 0, "k": [100, 100]},
              "r": {"a": 0, "k": 0},
              "o": {"a": 0, "k": 100}
            }
          ],
          "nm": "PinkRingGroup"
        }
      ],
      "ip": 0,
      "op": 180,
      "st": 0,
      "bm": 0
    },
    {
      "ddd": 0,
      "ind": 4,
      "ty": 4,
      "nm": "ShockwaveExpandingRing",
      "sr": 1,
      "ks": {
        "o": {
          "a": 1,
          "k": [
            {"t": 0, "s": [90], "e": [15]},
            {"t": 60, "s": [15], "e": [90]},
            {"t": 120, "s": [90], "e": [15]},
            {"t": 180, "s": [15]}
          ]
        },
        "r": {"a": 0, "k": 0},
        "p": {"a": 0, "k": [200, 200, 0]},
        "a": {"a": 0, "k": [0, 0, 0]},
        "s": {
          "a": 1,
          "k": [
            {"t": 0, "s": [30, 30, 100], "e": [160, 160, 100]},
            {"t": 60, "s": [30, 30, 100], "e": [160, 160, 100]},
            {"t": 120, "s": [30, 30, 100], "e": [160, 160, 100]},
            {"t": 180, "s": [160, 160, 100]}
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "d": 1,
              "ty": "el",
              "s": {"a": 0, "k": [220, 220]},
              "p": {"a": 0, "k": [0, 0]},
              "nm": "Ellipse"
            },
            {
              "ty": "st",
              "c": {"a": 0, "k": [1, 0.84, 0, 1]},
              "o": {"a": 0, "k": 95},
              "w": {"a": 0, "k": 6},
              "lc": 2,
              "lj": 2,
              "nm": "Stroke"
            },
            {
              "ty": "tr",
              "p": {"a": 0, "k": [0, 0]},
              "a": {"a": 0, "k": [0, 0]},
              "s": {"a": 0, "k": [100, 100]},
              "r": {"a": 0, "k": 0},
              "o": {"a": 0, "k": 100}
            }
          ],
          "nm": "ShockwaveGroup"
        }
      ],
      "ip": 0,
      "op": 180,
      "st": 0,
      "bm": 0
    }
  ]
}
""".trimIndent()

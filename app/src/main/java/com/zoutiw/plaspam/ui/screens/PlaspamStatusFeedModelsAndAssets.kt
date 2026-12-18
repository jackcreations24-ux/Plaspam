package com.zoutiw.plaspam.ui.screens

/**
 * Self-contained 60 FPS Lottie JSON animation for Status Emoji Reactions.
 * Features celebratory sparkle stars and radial burst rays with a 100% transparent background.
 */
val STATUS_REACTION_LOTTIE_JSON = """
{
  "v": "5.7.4",
  "fr": 60,
  "ip": 0,
  "op": 60,
  "w": 200,
  "h": 200,
  "nm": "StatusReactionSparkleBurst",
  "ddd": 0,
  "assets": [],
  "layers": [
    {
      "ddd": 0,
      "ind": 1,
      "ty": 4,
      "nm": "SparkleStarBurst",
      "sr": 1,
      "ks": {
        "o": {
          "a": 1,
          "k": [
            { "t": 0, "s": [100], "e": [90] },
            { "t": 35, "s": [90], "e": [0] },
            { "t": 60, "s": [0] }
          ]
        },
        "r": {
          "a": 1,
          "k": [
            { "t": 0, "s": [0], "e": [90] },
            { "t": 60, "s": [90] }
          ]
        },
        "p": { "a": 0, "k": [100, 100, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": {
          "a": 1,
          "k": [
            { "t": 0, "s": [40, 40, 100], "e": [125, 125, 100] },
            { "t": 35, "s": [125, 125, 100], "e": [145, 145, 100] },
            { "t": 60, "s": [145, 145, 100] }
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
              "sy": 1,
              "d": 1,
              "pt": { "a": 0, "k": 8 },
              "p": { "a": 0, "k": [0, 0] },
              "r": { "a": 0, "k": 0 },
              "ir": { "a": 0, "k": 34 },
              "is": { "a": 0, "k": 0 },
              "or": { "a": 0, "k": 76 },
              "os": { "a": 0, "k": 0 },
              "nm": "SparkleRays"
            },
            {
              "ty": "st",
              "c": { "a": 0, "k": [1, 0.84, 0.25, 1] },
              "o": { "a": 0, "k": 100 },
              "w": { "a": 0, "k": 4 },
              "lc": 2,
              "lj": 2,
              "nm": "GoldSparkleStroke"
            },
            {
              "ty": "tr",
              "p": { "a": 0, "k": [0, 0] },
              "a": { "a": 0, "k": [0, 0] },
              "s": { "a": 0, "k": [100, 100] },
              "r": { "a": 0, "k": 0 },
              "o": { "a": 0, "k": 100 }
            }
          ],
          "nm": "SparkleGroup"
        }
      ],
      "ip": 0,
      "op": 60,
      "st": 0,
      "bm": 0
    }
  ]
}
""".trimIndent()

data class StatusEditPayload(
    val statusId: String,
    val title: String,
    val content: String,
    val mediaUrl: String?,
    val backgroundGradientIndex: Int,
    val categoryBadge: String,
    val privacyAudience: String,
    val fontStyleIndex: Int,
    val textAlignIndex: Int
)

package com.example.data

data class DailyQuote(
  val tigrinyaText: String,
  val englishText: String,
  val referenceTigrinya: String,
  val referenceEnglish: String,
)

/**
 * Peaceful daily reflections & Scripture-inspired thoughts rotating across the 364-day plan.
 * The first two mirror the Psalm 119 references printed on the Mekelle 2019 EC PDF guide.
 */
object DailyInspiration {
  private val quotes = listOf(
    DailyQuote(
      tigrinyaText = "ቃልካ ንልበይ ጥዑምን መቐረትን ይህቦ፣ መዓልታዊ ንነፍሰይ የጽንዓ።",
      englishText = "God's Word brings lasting sweetness and quiet nourishment to the soul each day.",
      referenceTigrinya = "መዝ 119፡103",
      referenceEnglish = "Reflect on Psalm 119:103",
    ),
    DailyQuote(
      tigrinyaText = "ቃልካ ንመንገደይ ብርሃን እዩ፣ ኣብ ጽልማት እውን ስጉምተይ ይመርሕ።",
      englishText = "Scripture is a gentle lamp illuminating our steps through every season of life.",
      referenceTigrinya = "መዝ 119፡105",
      referenceEnglish = "Reflect on Psalm 119:105",
    ),
    DailyQuote(
      tigrinyaText = "ብጽሞና ምስ እግዚኣብሄር ዝተነበበ ሓደ ምዕራፍ ንምሉእ መዓልቲ ሰላም የምጽእ።",
      englishText = "A single chapter read with a quiet heart can carry peace across your entire day.",
      referenceTigrinya = "መዓልታዊ ምስትንታን",
      referenceEnglish = "Daily Meditation",
    ),
    DailyQuote(
      tigrinyaText = "እንተ ሓሊፍኩም እውን ከይተጨነቕኩም ብቐጻሊ መዓልቲ ቀጽሉ።",
      englishText = "If you miss a day, do not be discouraged — continue peacefully with the next reading.",
      referenceTigrinya = "መምርሒ መደብ ንባብ",
      referenceEnglish = "Reading Plan Grace Note",
    ),
    DailyQuote(
      tigrinyaText = "ምሕረት እግዚኣብሄር ኣብ ኩሉ ንግሆ ሓድሽ እዩ፣ እምነቱ እውን ኣይውዳእን።",
      englishText = "Every morning greets us with fresh mercy and steady faithfulness from God.",
      referenceTigrinya = "ሰቆ ኤር 3",
      referenceEnglish = "Reflect on Lamentations 3",
    ),
    DailyQuote(
      tigrinyaText = "ኣብ ክርስቶስ ዝተሰረተ ሰላም ካብ ዝኾነ ጭንቀት ይበልጽ።",
      englishText = "Peace anchored in Christ rises above passing worries and steadies our thoughts.",
      referenceTigrinya = "ፊል 4",
      referenceEnglish = "Reflect on Philippians 4",
    ),
    DailyQuote(
      tigrinyaText = "ቃልካ ኣብ ልበይ ምስ ዝነብር ጥበብካ ንዘረባይን ተግባረይን ይመርሖ።",
      englishText = "When God's Word settles deeply inside us, wisdom shapes both our speech and actions.",
      referenceTigrinya = "ቆሎ 3",
      referenceEnglish = "Reflect on Colossians 3",
    ),
    DailyQuote(
      tigrinyaText = "ብትሕትና ንእግዚኣብሄር ምስዓብ ፍትሕን ምሕረትን ኣብ ህይወትና የዕቢ።",
      englishText = "Walking humbly with God grows justice, steady mercy, and gentle patience within us.",
      referenceTigrinya = "ሚክ 6",
      referenceEnglish = "Reflect on Micah 6",
    ),
    DailyQuote(
      tigrinyaText = "እሙን ጓሳና ኣብ ልምሉም መስክ የዕርፈና፣ ናብ ህዱእ ማይ እውን ይመርሓና።",
      englishText = "Our faithful Shepherd leads weary hearts beside calm waters and restores our strength.",
      referenceTigrinya = "መዝ 23",
      referenceEnglish = "Reflect on Psalm 23",
    ),
    DailyQuote(
      tigrinyaText = "ትዕግስትን ምስጋናን ንእምነትና ኣብ ማእከል ፈተናታት ጽኑዕ ይገብርዎ።",
      englishText = "Gratitude and patient prayer keep faith steady even in demanding seasons.",
      referenceTigrinya = "1 ተሰ 5",
      referenceEnglish = "Reflect on 1 Thessalonians 5",
    ),
    DailyQuote(
      tigrinyaText = "ኣብ ዝኾነ ዕለት ክትጅምሩ ትኽእሉ ኢኹም — ሎሚ ሰናይ ጅማሮ እዩ።",
      englishText = "You can begin on any day — opening God's Word today is always a blessed step.",
      referenceTigrinya = "መምርሒ መደብ ንባብ",
      referenceEnglish = "Reading Plan Encouragement",
    ),
    DailyQuote(
      tigrinyaText = "ፍቕሪ እግዚኣብሄር ንፍርሃት የርሕቆ፣ ንልብና እውን ብጽኑዕ ተስፋ ይመልኦ።",
      englishText = "God's steadfast love quiets fear and fills our hearts with gentle, living hope.",
      referenceTigrinya = "1 ዮሃ 4",
      referenceEnglish = "Reflect on 1 John 4",
    ),
  )

  fun quoteForDay(dayNumber: Int): DailyQuote {
    val idx = ((dayNumber - 1).coerceAtLeast(0)) % quotes.size
    return quotes[idx]
  }
}

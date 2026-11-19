package dev.clean.words.generators.strands

/** The first answer names the theme. Each remaining slot supplies one related answer. */
internal data class StrandsTheme(
    val id: String,
    val clue: String,
    val explanation: String,
    val spanningAnswer: String,
    val slots: List<List<String>>,
)

/** Original theme groupings and clues. English words were chosen for everyday familiarity. */
internal object StrandsThemes {
    const val version = "strands-original-themes-v2"

    val entries = listOf(
        theme("tea", "Around the teapot", "Things to serve or use at tea time", "TEATIME",
            "SUGAR HONEY SCONE", "KETTLE TEACUP SAUCER", "COOKIE MUFFIN BUTTER", "BISCUIT", "STRAINER", "CREAM", "JAMS"),
        theme("sewing", "One stitch at a time", "Supplies used in sewing", "SEWING",
            "THREAD BOBBIN FABRIC", "NEEDLE", "BUTTON ZIPPER STRAPS", "THIMBLE", "PATTERN", "SHEARS", "PINS"),
        theme("pottery", "From clay to kiln", "Pottery makers, tools, finishes, and pieces", "POTTERY",
            "GLAZE WHEEL SLIPS", "POTTER", "VESSEL TEACUP SAUCER", "FIRING", "PITCHER", "KILN", "TUMBLER"),
        theme("hiking", "Take the high trail", "Terrain and equipment on a hike", "HIKING",
            "TRAIL RIDGE SLOPE", "CANYON FOREST SUMMIT", "COMPASS", "RUCKSACK", "MAPS", "BOOTS", "WALKING"),
        theme("birds", "A feathered bunch", "Different kinds of birds", "BIRDLIFE",
            "ROBIN EAGLE HERON", "FINCH CRANE QUAIL", "GOOSE", "WOODPECKER", "SPARROW", "FLAMINGO"),
        theme("dessert", "Save room for this", "Sweet things to have after a meal", "DESSERT",
            "CAKES FUDGE TARTS", "COOKIE MUFFIN SUNDAE", "ECLAIR", "PARFAIT", "SORBET", "TRIFLE", "ICING"),
        theme("clothes", "What shall I wear?", "Pieces of clothing in an outfit", "OUTFIT",
            "SHIRT PANTS SKIRT", "JACKET BLAZER SHORTS", "SWEATER", "TROUSERS", "CARDIGAN", "VEST", "BELT"),
        theme("art", "At the easel", "Materials and preparation for a painting", "PAINTING",
            "OILS WASH TINT", "CANVAS SKETCH PENCIL", "PRIMER", "ACRYLIC", "BRUSH", "PALETTE", "FRAME"),
        theme("orchard", "Pick your own", "Growing and gathering fruit in an orchard", "ORCHARD",
            "APPLE PEACH PLUMS", "CHERRY QUINCE", "BLOOM", "HARVEST", "PRUNING", "SAPLING", "BUDS"),
        theme("lunch", "Between two slices", "Sandwich fillings and toppings", "SANDWICH",
            "TUNA BEEF PORK", "PICKLE CHEESE TOMATO", "ONIONS PEPPER RELISH", "LETTUCE", "MUSTARD", "BREAD", "ROLLS"),
        theme("gems", "A little sparkle", "Stones used in jewelry", "GEMSTONE",
            "TOPAZ AGATE PEARL", "ZIRCON GARNET QUARTZ", "JASPER", "AMETHYST", "SAPPHIRE", "EMERALD"),
        theme("dogs", "Who's a good dog?", "Familiar breeds of domestic dog", "CANINES",
            "BOXER CORGI HUSKY", "BEAGLE POODLE COLLIE", "BASSET", "TERRIER", "LABRADOR", "AKITA", "PUGS"),
        theme("reptiles", "Sun on the scales", "Kinds of scaly reptiles", "REPTILES",
            "BOAS ASPS", "LIZARD TURTLE IGUANA", "PYTHON", "CHAMELEON", "ALLIGATOR", "GECKOS"),
        theme("pasta", "Bring water to a boil", "Shapes of pasta", "NOODLES",
            "PENNE SHELL", "ROTINI", "MACARONI RIGATONI LINGUINE", "RAVIOLI", "FUSILLI", "ZITI", "ORZO"),
        theme("laundry", "Tumble and fold", "Things to wash and equipment for doing laundry", "LAUNDRY",
            "TOWEL SHIRT SOCKS", "WASHER HAMPER BASKET", "DRYING", "DETERGENT", "BLEACH", "SUDS", "JEANS"),
        theme("library", "Between the stacks", "Books and other things you find in a library", "LIBRARY",
            "NOVEL ATLAS BOOKS", "VOLUME COMICS MANUAL", "MEMOIR", "MAGAZINE", "HANDBOOK", "CATALOGS"),
        theme("lab", "On the lab bench", "Equipment and specimens for a science experiment", "SCIENCE",
            "FLASK SCALE TUBES", "BEAKER FUNNEL LITMUS", "GLOVES", "GOGGLES", "SPECIMEN", "SLIDE", "VIAL"),
        theme("camping", "A night under the stars", "Things to use on a camping trip in the forest", "CAMPING",
            "TENTS STOVE MATCH", "COOLER STAKES", "FOREST", "CAMPFIRE", "BACKPACK", "LANTERNS"),
        theme("beach", "Where the water meets the sand", "Things to find or bring to the beach", "BEACHES",
            "WAVES TIDES", "SHELL DUNES SHORE", "TOWEL", "SEAGULL", "SUNSCREEN", "BUCKET", "SURF"),
        theme("carnival", "Step right up", "Attractions, tickets, and prizes at a carnival", "CARNIVAL",
            "RIDE GAME FAIR", "TICKET PRIZES ARCADE", "MIDWAY", "CAROUSEL", "PRETZELS", "FUNHOUSE"),
    )

    private fun theme(id: String, clue: String, explanation: String, span: String, vararg slots: String) =
        StrandsTheme(id, clue, explanation, span, slots.map { it.split(' ') })
}

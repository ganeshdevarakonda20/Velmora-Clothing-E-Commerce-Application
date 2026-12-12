package com.ecommerce.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    private static final String[] TSHIRT_PHOTOS = {
        "https://images.unsplash.com/photo-1521572267360-ee0c2909d518?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1576566588028-4147f3842f27?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1503342217505-b0a15ec3261c?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1562157873-818bc0726f68?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1529374255404-311a2a4f1fd9?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1618354691373-d851c5c3a990?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1581655353564-df123a1eb820?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1622445268480-1a4e12e02b80?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1527719327859-c6ce80353573?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1503342394128-c104d54dba01?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1586790170083-2f9ceadc732d?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] SHIRT_PHOTOS = {
        "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1598033129183-c4f50c736f10?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1607345366928-199ea26cfe3e?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1594938298603-c8148c4dae35?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1620012253295-c15c429f66bf?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1603252109303-2751441dd157?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1589310243389-96a5483213a8?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1621072156002-e2fccdc0b176?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1604695573706-53170668f6a6?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1516257984-b1b4d707412e?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] PANTS_JEANS_PHOTOS = {
        "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1542272604-780c96856592?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1584370848010-d7fe6bc767ec?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1551854838-212c50b4c184?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1506629082955-511b1aa562c8?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1517445312882-bc9910d016b7?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1604176354204-9268737828e4?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1565084888279-aca607ecce0c?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] TRACK_PANTS_PHOTOS = {
        "https://images.unsplash.com/photo-1552902865-b72c031ac5ea?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1517438476312-10d79c077509?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1580906853149-f82f7601d205?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1518611012118-696072aa579a?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1556906781-9a412961c28c?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] KURTA_ETHNIC_PHOTOS = {
        "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1597983073493-88cd35cf93b0?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1617627143750-d86bc21e42bb?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1610030469850-8b981e7d23a2?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1605518216938-7c31b7b14ad0?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] COORD_PHOTOS = {
        "https://images.unsplash.com/photo-1539109136881-3be0616acf4b?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1509631179647-0177331693ae?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1558769132-cb1aea458c5e?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] WOMEN_TOP_PHOTOS = {
        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1485230895905-ec40ba36b9bc?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1508427953056-b00b8d78ebf5?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1483985988355-763728e1935b?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] WOMEN_PANTS_JEANS_PHOTOS = {
        "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1584370848010-d7fe6bc767ec?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1506629082955-511b1aa562c8?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1551854838-212c50b4c184?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1594633312681-425c7b97ccd1?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1509551388413-e18d0ac5d495?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] WOMEN_DRESS_PHOTOS = {
        "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1496747611176-843222e1e57c?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1566737236500-c8ac43014a67?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1502716119720-b23a93e5fe1b?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1539008835657-9e8e9680c956?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1568252542512-9fe8fe9c87bb?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] FOOTWEAR_PHOTOS = {
        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1560769629-975ec94e6a86?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1514989940723-e8e51635b782?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1543163521-1bf539c55dd2?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1608231387042-66d1773070a5?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1600185365926-3a2ce3cdb9eb?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1551107696-a4b0c5a0d9a2?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1515955656352-a1fa3ffcd111?auto=format&fit=crop&w=800&q=85"
    };

    private static final String[] KIDS_PHOTOS = {
        "https://images.unsplash.com/photo-1519457431-44ccd64a579b?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1622290291468-a28f7a7dc6a8?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1503944583220-79d8926ad5e2?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1518831959646-742c3a14ebf7?auto=format&fit=crop&w=800&q=85",
        "https://images.unsplash.com/photo-1471286174890-9c112ffca5b4?auto=format&fit=crop&w=800&q=85"
    };

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, Category> categoryMap = ensureCategories();
        List<Product> existingProducts = productRepository.findAll();

        // 1. Seed Footwear if missing or sparse
        long footwearCount = existingProducts.stream()
                .filter(p -> p.getCategory() != null && p.getCategory().getCategoryName().equalsIgnoreCase("Footwear"))
                .count();
        if (footwearCount < 8) {
            seedFootwearProducts(categoryMap.get("Footwear"));
        }

        // 2. Ensure ZARA & major brands have products across Men's & Women's categories
        long zaraCount = existingProducts.stream()
                .filter(p -> p.getName() != null && p.getName().toUpperCase().contains("ZARA"))
                .count();
        if (zaraCount < 8) {
            seedZaraCollection(categoryMap);
        }

        // 3. Ensure Kids & Jeans categories have products
        ensureCategoryHasProducts(categoryMap.get("Kids"), existingProducts, Arrays.asList(
            createProduct("ZARA Kids Graphic Cotton Tee", "100% soft organic cotton everyday graphic t-shirt for kids.", 799, 40, "ZARA", "6-8Y", "Sky Blue", KIDS_PHOTOS[0], categoryMap.get("Kids")),
            createProduct("H&M Kids Denim Dungaree Set", "Durable stretch denim dungaree paired with a striped cotton tee.", 1499, 35, "H&M", "8-10Y", "Indigo", KIDS_PHOTOS[1], categoryMap.get("Kids")),
            createProduct("THE SOULED STORE Kids Printed Hoodie", "Warm brushed fleece hoodie with playful superhero print.", 1199, 30, "THE SOULED STORE", "10-12Y", "Red", KIDS_PHOTOS[2], categoryMap.get("Kids"))
        ));

        ensureCategoryHasProducts(categoryMap.get("Jeans"), existingProducts, Arrays.asList(
            createProduct("LEVI'S 511 Slim Tapered Vintage Jeans", "Classic mid-rise slim tapered jeans in dark indigo wash.", 2799, 45, "LEVI'S", "32", "Dark Indigo", PANTS_JEANS_PHOTOS[1], categoryMap.get("Jeans")),
            createProduct("ZARA Relaxed Baggy Straight Jeans", "90s-inspired baggy straight fit denim with raw hem.", 2999, 35, "ZARA", "32", "Washed Blue", PANTS_JEANS_PHOTOS[0], categoryMap.get("Jeans")),
            createProduct("FLYING MACHINE Distressed Charcoal Jeans", "Stretchable slim fit denim with subtle whiskering.", 1899, 50, "FLYING MACHINE", "30", "Charcoal", PANTS_JEANS_PHOTOS[4], categoryMap.get("Jeans"))
        ));

        // 4. Seed curated Men & Women catalog across brands if not already present
        seedCuratedMenAndWomenCatalog(categoryMap);

        // 5. Ensure every product has an image strictly matching its category & product type
        assignCategoryRelevantImages();
    }

    private Map<String, Category> ensureCategories() {
        String[][] requiredCategories = {
            {"T-Shirts", "Oversized, Graphic, Drop-Shoulder & Solid Minimal Tees"},
            {"Shirts", "Cuban Collar, Oxford, Casual Linen & Corduroy Shirts"},
            {"Pants", "Baggy Denim, Utility Cargo, Chinos & Pleated Trousers"},
            {"Jeans", "Slim Fit, Straight, Baggy & Distressed Vintage Denims"},
            {"Track Pants", "Fleece Joggers & Streetwear Cargo Sweats"},
            {"Kurtas", "Short Kurtas, Bandhgala & Festive Ethnic Sets"},
            {"Co-ord Sets", "Monochrome Streetwear & Vacation Resort Sets"},
            {"Women Tops", "Aesthetic Tops, Corsets, Crop Tees & Draped Blouses"},
            {"Women Dresses", "Maxi Gowns, Bodycon & Casual Slip Dresses"},
            {"Footwear", "Chunky Sneakers, Casual Loafers, Minimal Trainers & Heels"},
            {"Kids", "Vibrant Casuals, Everyday Cotton Tees, Dungarees & Sets"}
        };

        List<Category> allCategories = categoryRepository.findAll();
        Map<String, Category> map = new HashMap<>();
        for (Category c : allCategories) {
            map.put(c.getCategoryName().toLowerCase(), c);
        }

        Map<String, Category> result = new HashMap<>();
        for (String[] entry : requiredCategories) {
            String name = entry[0];
            String desc = entry[1];
            Category existing = map.get(name.toLowerCase());
            if (existing == null) {
                existing = categoryRepository.save(new Category(name, desc));
            }
            result.put(name, existing);
        }
        return result;
    }

    private void seedFootwearProducts(Category footwearCat) {
        if (footwearCat == null) return;
        List<Product> footwearList = Arrays.asList(
            createProduct("ZARA Minimalist Leather Court Sneakers", "Men's clean low-top court sneakers crafted in supple leather with cushioned insole.", 3499, 40, "ZARA", "UK 9", "Crisp White", FOOTWEAR_PHOTOS[0], footwearCat),
            createProduct("SNITCH Chunky Streetwear Trainers", "Men's bold paneled chunky sole sneakers engineered for all-day urban comfort.", 2799, 35, "SNITCH", "UK 8", "Slate Grey", FOOTWEAR_PHOTOS[1], footwearCat),
            createProduct("SUPERDRY Retro Suede Running Shoes", "Men's breathable mesh and suede retro trainers with high-grip outsole.", 3999, 30, "SUPERDRY", "UK 10", "Navy & White", FOOTWEAR_PHOTOS[2], footwearCat),
            createProduct("RARE RABBIT Handcrafted Penny Loafers", "Men's burnished leather slip-on loafers tailored for smart-casual evenings.", 4299, 25, "RARE RABBIT", "UK 9", "Espresso Brown", FOOTWEAR_PHOTOS[3], footwearCat),
            createProduct("ZARA Women Strappy Block Heel Sandals", "Women's square-toe cushioned block heels for effortless evening elegance.", 2999, 30, "ZARA", "UK 6", "Champagne Gold", FOOTWEAR_PHOTOS[6], footwearCat),
            createProduct("H&M Women Platform Canvas Sneakers", "Women's lightweight high-platform lace-up sneakers for everyday street style.", 2199, 45, "H&M", "UK 5", "Ivory", FOOTWEAR_PHOTOS[4], footwearCat),
            createProduct("LEVI'S High-Top Heritage Canvas Boots", "Unisex rugged canvas and rubber-toe high-top sneakers with vintage stitching.", 3199, 32, "LEVI'S", "UK 8", "Black", FOOTWEAR_PHOTOS[5], footwearCat),
            createProduct("THE SOULED STORE Urban Knit Slip-On Shoes", "Lightweight breathable knit slip-on trainers with memory foam footbed.", 1999, 50, "THE SOULED STORE", "UK 9", "Charcoal", FOOTWEAR_PHOTOS[7], footwearCat),
            createProduct("FLYING MACHINE Classic Sport Trainers", "Men's athletic-inspired low-top trainers with contrast heel tab.", 2499, 38, "FLYING MACHINE", "UK 9", "Cobalt Blue", FOOTWEAR_PHOTOS[8], footwearCat),
            createProduct("ZARA Women Pointed Toe Mules", "Women's minimalist pointed-toe slip-on mules in soft matte finish.", 2699, 28, "ZARA", "UK 6", "Jet Black", FOOTWEAR_PHOTOS[9], footwearCat)
        );
        productRepository.saveAll(footwearList);
    }

    private void seedZaraCollection(Map<String, Category> categoryMap) {
        List<Product> zaraProducts = Arrays.asList(
            createProduct("ZARA Heavyweight Boxy Oversized T-Shirt", "Men's 260 GSM combed cotton drop-shoulder boxy tee with clean crew neck.", 1499, 50, "ZARA", "L", "Onyx Black", TSHIRT_PHOTOS[0], categoryMap.get("T-Shirts")),
            createProduct("ZARA Textured Cuban Collar Linen Shirt", "Men's breathable pure European linen resort shirt with relaxed drape.", 2499, 40, "ZARA", "M", "Sand Beige", SHIRT_PHOTOS[0], categoryMap.get("Shirts")),
            createProduct("ZARA Pleated Wide-Leg Tailored Trousers", "Men's contemporary double-pleated wide-leg trousers in fluid twill.", 2999, 35, "ZARA", "32", "Charcoal", PANTS_JEANS_PHOTOS[2], categoryMap.get("Pants")),
            createProduct("ZARA Women Satin Draped Corset Top", "Women's structured satin bustier corset top with sweetheart neckline.", 2299, 30, "ZARA", "S", "Champagne", WOMEN_TOP_PHOTOS[0], categoryMap.get("Women Tops")),
            createProduct("ZARA Women Asymmetric Midi Slip Dress", "Women's bias-cut fluid satin midi dress for evening occasions.", 3499, 28, "ZARA", "M", "Emerald Green", WOMEN_DRESS_PHOTOS[0], categoryMap.get("Women Dresses")),
            createProduct("ZARA Utility Parachute Cargo Pants", "Men's relaxed multi-pocket parachute cargo pants with adjustable cuffs.", 2799, 42, "ZARA", "32", "Olive Green", PANTS_JEANS_PHOTOS[3], categoryMap.get("Pants")),
            createProduct("ZARA Monochrome Resort Co-ord Set", "Men's matching textured short-sleeve shirt and relaxed drawstring shorts.", 3299, 25, "ZARA", "L", "Off White", COORD_PHOTOS[0], categoryMap.get("Co-ord Sets")),
            createProduct("ZARA Washed Graphic Streetwear T-Shirt", "Men's acid-washed oversized cotton tee with minimalist back typography.", 1699, 45, "ZARA", "M", "Washed Grey", TSHIRT_PHOTOS[1], categoryMap.get("T-Shirts"))
        );
        productRepository.saveAll(zaraProducts);
    }

    private void ensureCategoryHasProducts(Category cat, List<Product> existing, List<Product> defaults) {
        if (cat == null) return;
        boolean hasAny = existing.stream()
                .anyMatch(p -> p.getCategory() != null && p.getCategory().getCategoryId() == cat.getCategoryId());
        if (!hasAny) {
            productRepository.saveAll(defaults);
        }
    }

    private void seedCuratedMenAndWomenCatalog(Map<String, Category> categoryMap) {
        List<Product> existing = productRepository.findAll();
        Set<String> existingNames = new HashSet<>();
        for (Product p : existing) {
            if (p.getName() != null) {
                existingNames.add(p.getName().trim().toLowerCase());
            }
        }

        List<Product> candidates = Arrays.asList(
            // Men's Shirts
            createProduct("SNITCH Textured Popcorn Cuban Shirt", "Men's breathable textured resort-collar shirt in relaxed modern fit.", 1399, 45, "SNITCH", "L", "Ivory", SHIRT_PHOTOS[1], categoryMap.get("Shirts")),
            createProduct("RARE RABBIT Luxury Linen Mandarin Shirt", "Men's pure European linen mandarin-collar shirt with mother-of-pearl buttons.", 2899, 35, "RARE RABBIT", "M", "Sage Green", SHIRT_PHOTOS[2], categoryMap.get("Shirts")),
            createProduct("LEVI'S Classic Oxford Button-Down Shirt", "Men's timeless brushed cotton Oxford shirt for work and weekend.", 2199, 40, "LEVI'S", "L", "Sky Blue", SHIRT_PHOTOS[3], categoryMap.get("Shirts")),
            createProduct("H&M Relaxed Corduroy Overshirt", "Men's heavyweight soft-wale corduroy overshirt with twin chest pockets.", 2499, 30, "H&M", "M", "Espresso", SHIRT_PHOTOS[4], categoryMap.get("Shirts")),
            createProduct("SUPERDRY Vintage Madras Check Shirt", "Men's yarn-dyed cotton check shirt with washed vintage finish.", 2699, 32, "SUPERDRY", "L", "Navy Check", SHIRT_PHOTOS[5], categoryMap.get("Shirts")),

            // Men's T-Shirts
            createProduct("SNITCH Drop-Shoulder Waffle Knit Tee", "Men's heavyweight waffle-knit oversized t-shirt in clean solid tone.", 1199, 55, "SNITCH", "M", "Forest Green", TSHIRT_PHOTOS[2], categoryMap.get("T-Shirts")),
            createProduct("THE SOULED STORE Oversized Street Graphic Tee", "Men's 240 GSM pure cotton drop-shoulder graphic streetwear t-shirt.", 999, 60, "THE SOULED STORE", "L", "Jet Black", TSHIRT_PHOTOS[3], categoryMap.get("T-Shirts")),
            createProduct("RARE RABBIT Mercerized Polo T-Shirt", "Men's silky mercerized cotton knit polo with contrast tipping.", 2299, 35, "RARE RABBIT", "M", "Burgundy", TSHIRT_PHOTOS[4], categoryMap.get("T-Shirts")),

            // Men's Pants & Jeans
            createProduct("SNITCH Baggy Utility Cargo Trousers", "Men's multi-pocket ripstop cotton cargo pants with relaxed straight leg.", 1999, 45, "SNITCH", "32", "Khaki", PANTS_JEANS_PHOTOS[5], categoryMap.get("Pants")),
            createProduct("RARE RABBIT Slim Tapered Stretch Chinos", "Men's tailored cotton-elastane chinos engineered for crisp everyday comfort.", 2599, 38, "RARE RABBIT", "32", "Stone Beige", PANTS_JEANS_PHOTOS[6], categoryMap.get("Pants")),
            createProduct("LEVI'S 501 Original Straight Fit Jeans", "Men's iconic straight-leg button-fly denim in vintage mid-wash.", 3299, 40, "LEVI'S", "32", "Mid Indigo", PANTS_JEANS_PHOTOS[7], categoryMap.get("Jeans")),

            // Women's Shirts & Tops
            createProduct("ZARA Women Poplin Oversized Button Shirt", "Women's crisp cotton poplin boyfriend shirt with dropped shoulders.", 2299, 40, "ZARA", "S", "Crisp White", WOMEN_TOP_PHOTOS[1], categoryMap.get("Women Tops")),
            createProduct("H&M Women Linen Blend Relaxed Shirt", "Women's airy linen-viscose resort shirt tailored for effortless summer layering.", 1799, 45, "H&M", "M", "Soft Beige", WOMEN_TOP_PHOTOS[2], categoryMap.get("Women Tops")),
            createProduct("ZARA Women Ribbed Square-Neck Crop Top", "Women's sculpted stretch-rib knit top with flattering square neckline.", 1299, 50, "ZARA", "S", "Espresso", WOMEN_TOP_PHOTOS[3], categoryMap.get("Women Tops")),
            createProduct("SUPERDRY Women Vintage Graphic Boxy Tee", "Women's soft-wash cotton boxy t-shirt with subtle chest emblem.", 1499, 36, "SUPERDRY", "M", "Blush Pink", WOMEN_TOP_PHOTOS[4], categoryMap.get("T-Shirts")),

            // Women's Pants & Jeans
            createProduct("ZARA Women High-Waist Wide-Leg Trousers", "Women's tailored high-rise pleated wide-leg trousers with fluid drape.", 2799, 35, "ZARA", "28", "Cream", WOMEN_PANTS_JEANS_PHOTOS[0], categoryMap.get("Pants")),
            createProduct("LEVI'S Women Ribcage Straight Ankle Jeans", "Women's highest-rise straight-fit vintage denim with ankle crop.", 2999, 40, "LEVI'S", "28", "Light Wash", WOMEN_PANTS_JEANS_PHOTOS[1], categoryMap.get("Jeans")),
            createProduct("H&M Women Relaxed Mom Fit High Jeans", "Women's rigid cotton denim in classic high-waisted tapered mom silhouette.", 2199, 42, "H&M", "30", "Vintage Blue", WOMEN_PANTS_JEANS_PHOTOS[2], categoryMap.get("Jeans")),

            // Women's Dresses & Co-ords
            createProduct("H&M Women Floral Wrap Midi Dress", "Women's breezy georgette wrap midi dress with flutter sleeves.", 2499, 30, "H&M", "S", "Sage Floral", WOMEN_DRESS_PHOTOS[1], categoryMap.get("Women Dresses")),
            createProduct("ZARA Women Pleated Halter Cocktail Dress", "Women's flowing pleated satin halter dress for evening occasions.", 3799, 25, "ZARA", "M", "Midnight Black", WOMEN_DRESS_PHOTOS[2], categoryMap.get("Women Dresses")),
            createProduct("ZARA Women Linen Blazer & Short Co-ord Set", "Women's tailored single-breasted linen blazer with matching high-waist shorts.", 3999, 24, "ZARA", "M", "Sand", COORD_PHOTOS[1], categoryMap.get("Co-ord Sets")),

            // Men's & Women's Kurtas & Track Pants
            createProduct("RARE RABBIT Men Embroidered Bandhgala Kurta", "Men's festive cotton-silk short kurta with subtle collar embroidery.", 2699, 30, "RARE RABBIT", "L", "Ivory Gold", KURTA_ETHNIC_PHOTOS[0], categoryMap.get("Kurtas")),
            createProduct("ZARA Women Chikankari Cotton Straight Kurta", "Women's breathable handloom-inspired straight kurta with delicate threadwork.", 2199, 35, "ZARA", "M", "Powder Blue", KURTA_ETHNIC_PHOTOS[1], categoryMap.get("Kurtas")),
            createProduct("SUPERDRY Men Heavyweight Fleece Track Pants", "Men's brushed-fleece tapered joggers with zip pockets and embroidered logo.", 2499, 40, "SUPERDRY", "L", "Heather Grey", TRACK_PANTS_PHOTOS[0], categoryMap.get("Track Pants")),
            createProduct("H&M Women High-Waist Relaxed Joggers", "Women's soft organic cotton-blend wide joggers with elasticated cuffs.", 1599, 45, "H&M", "S", "Oatmeal", TRACK_PANTS_PHOTOS[1], categoryMap.get("Track Pants"))
        );

        List<Product> toSave = new ArrayList<>();
        for (Product candidate : candidates) {
            if (candidate.getCategory() == null) continue;
            String key = candidate.getName().trim().toLowerCase();
            if (!existingNames.contains(key)) {
                toSave.add(candidate);
                existingNames.add(key);
            }
        }

        if (!toSave.isEmpty()) {
            productRepository.saveAll(toSave);
        }
    }

    private String[] resolvePoolForProduct(Product p) {
        String catName = (p.getCategory() != null && p.getCategory().getCategoryName() != null)
                ? p.getCategory().getCategoryName().toLowerCase()
                : "";
        String prodName = p.getName() != null ? p.getName().toLowerCase() : "";
        String combined = catName + " " + prodName;
        boolean isWomen = prodName.contains("women") || prodName.contains("ladies") || catName.contains("women");

        if (catName.contains("footwear") || prodName.contains("shoe") || prodName.contains("sneaker")
                || prodName.contains("loafer") || prodName.contains("heel") || prodName.contains("boot")
                || prodName.contains("mule") || prodName.contains("trainer")) {
            return FOOTWEAR_PHOTOS;
        }
        if (catName.contains("kid") || prodName.contains("kid") || prodName.contains("boy") || prodName.contains("girl")) {
            return KIDS_PHOTOS;
        }
        if (catName.contains("dress") || prodName.contains("dress") || prodName.contains("gown")) {
            return WOMEN_DRESS_PHOTOS;
        }
        if (catName.contains("women top") || prodName.contains("corset") || prodName.contains("blouse") || prodName.contains("crop")
                || (isWomen && (prodName.contains("shirt") || prodName.contains("tee") || prodName.contains("top")))) {
            return WOMEN_TOP_PHOTOS;
        }
        if (catName.contains("kurta") || prodName.contains("kurta") || prodName.contains("ethnic") || prodName.contains("sherwani")) {
            return KURTA_ETHNIC_PHOTOS;
        }
        if (catName.contains("track") || prodName.contains("track") || prodName.contains("jogger") || prodName.contains("sweatpant")) {
            return TRACK_PANTS_PHOTOS;
        }
        if (catName.contains("co-ord") || prodName.contains("co-ord")) {
            return COORD_PHOTOS;
        }
        if (catName.contains("pant") || catName.contains("jean") || catName.contains("cargo") || catName.contains("denim")
                || prodName.contains("pant") || prodName.contains("jean") || prodName.contains("cargo") || prodName.contains("trouser") || prodName.contains("chino")) {
            return isWomen ? WOMEN_PANTS_JEANS_PHOTOS : PANTS_JEANS_PHOTOS;
        }
        if (catName.contains("t-shirt") || prodName.contains("t-shirt") || prodName.contains("tee")) {
            return TSHIRT_PHOTOS;
        }
        if (combined.contains("shirt")) {
            return SHIRT_PHOTOS;
        }
        return TSHIRT_PHOTOS;
    }

    private void assignCategoryRelevantImages() {
        List<Product> allProducts = productRepository.findAll();
        Map<String[], Integer> poolCounters = new HashMap<>();
        Set<String> usedUrls = new HashSet<>();
        List<Product> updated = new ArrayList<>();

        for (Product p : allProducts) {
            String[] pool = resolvePoolForProduct(p);
            Set<String> poolSet = new HashSet<>(Arrays.asList(pool));
            String currentUrl = p.getImageUrl();

            // Check if current image already belongs to the correct category pool AND isn't a duplicate
            boolean isValidForCategory = currentUrl != null && !currentUrl.trim().isEmpty() && poolSet.contains(currentUrl);
            boolean isDuplicate = currentUrl != null && usedUrls.contains(currentUrl);

            if (!isValidForCategory || isDuplicate) {
                int idx = poolCounters.getOrDefault(pool, 0);
                String chosen = null;

                for (int attempt = 0; attempt < pool.length; attempt++) {
                    String candidate = pool[(idx + attempt) % pool.length];
                    if (!usedUrls.contains(candidate)) {
                        chosen = candidate;
                        poolCounters.put(pool, (idx + attempt + 1) % pool.length);
                        break;
                    }
                }

                if (chosen == null) {
                    String base = pool[idx % pool.length];
                    poolCounters.put(pool, (idx + 1) % pool.length);
                    chosen = base + "&sig=" + p.getProductId();
                }

                p.setImageUrl(chosen);
                usedUrls.add(chosen);
                updated.add(p);
            } else {
                usedUrls.add(currentUrl);
            }
        }

        if (!updated.isEmpty()) {
            productRepository.saveAll(updated);
        }
    }

    private Product createProduct(String name, String desc, double price, int stock, String brand,
                                  String size, String color, String imageUrl, Category category) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setStockQuantity(stock);
        p.setBrand(brand);
        p.setSize(size);
        p.setColor(color);
        p.setImageUrl(imageUrl);
        p.setCategory(category);
        return p;
    }
}

package hr.algebra.jbernardic.javaweb.config;

import hr.algebra.jbernardic.javaweb.model.Category;
import hr.algebra.jbernardic.javaweb.model.Product;
import hr.algebra.jbernardic.javaweb.model.User;
import hr.algebra.jbernardic.javaweb.model.enums.Role;
import hr.algebra.jbernardic.javaweb.repository.CategoryRepository;
import hr.algebra.jbernardic.javaweb.repository.ProductRepository;
import hr.algebra.jbernardic.javaweb.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedUsers();
        seedCatalog();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;
        createUser("admin", "admin123", Role.ADMIN);
        createUser("user", "user123", Role.USER);
    }

    private void createUser(String username, String password, Role role) {
        var user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        userRepository.save(user);
    }

    private void seedCatalog() {
        if (categoryRepository.count() > 0) return;

        var yugioh   = save("YuGiOh");
        var pokemon  = save("Pokemon");
        var onePiece = save("OnePiece");

        product("Blue-Eyes White Dragon",    "Secret Rare",  "This legendary dragon is a powerful engine of destruction. Virtually invincible.",       "24.99", yugioh,   "https://images.ygoprodeck.com/images/cards/89631139.jpg");
        product("Dark Magician",             "Ultra Rare",   "The ultimate wizard in terms of attack and defense. A timeless classic.",                "12.99", yugioh,   "https://images.ygoprodeck.com/images/cards/46986414.jpg");
        product("Exodia the Forbidden One",  "Ultra Rare",   "Obliterate! All enemies when this forbidden creature is finally summoned.",              "49.99", yugioh,   "https://images.ygoprodeck.com/images/cards/33396948.jpg");
        product("Red-Eyes Black Dragon",     "Rare",         "A ferocious dragon with a deadly attack. Said to be the true king of dragons.",          "8.99",  yugioh,   "https://images.ygoprodeck.com/images/cards/74677422.jpg");
        product("Slifer the Sky Dragon",     "God Card",     "One of the three Egyptian God Cards, wielded by Yugi Muto during Battle City.",          "34.99", yugioh,   "https://images.ygoprodeck.com/images/cards/10000020.jpg");

        product("Charizard EX",              "Holo Rare",    "Flies around the sky exhaling intense fire. One of the most iconic cards ever printed.", "34.99", pokemon,  "https://images.pokemontcg.io/base1/4_hires.png");
        product("Pikachu",                   "Common",       "When angered, it discharges the energy stored in the pouches in its cheeks.",            "0.99",  pokemon,  "https://images.pokemontcg.io/base1/58_hires.png");
        product("Mewtwo GX",                 "Ultra Rare",   "Created from Mew's DNA. Said to have the most savage heart among all Pokémon.",         "19.99", pokemon,  "https://images.pokemontcg.io/shininglegends/39_hires.png");
        product("Gengar VMAX",               "Secret Rare",  "Shadows move like living darkness, swallowing anyone foolish enough to stand nearby.",   "29.99", pokemon,  "https://images.pokemontcg.io/fusionstrike/157_hires.png");
        product("Umbreon VMAX",              "Alt Art Rare", "On nights of the new moon, the patterns on its body glow blue and it wanders the dark.", "44.99", pokemon,  "https://images.pokemontcg.io/evolving-skies/95_hires.png");

        product("Monkey D. Luffy",           "Leader Rare",  "Captain of the Straw Hat Pirates, wielder of the Gum-Gum Fruit power.",                "8.99",  onePiece, "https://limitlesstcg.nyc3.cdn.digitaloceanspaces.com/one-piece/OP05/OP05-060_EN.webp");
        product("Roronoa Zoro",              "Rare",         "Swordsman of the Straw Hat Pirates who wields three swords simultaneously.",            "6.99",  onePiece, "https://limitlesstcg.nyc3.cdn.digitaloceanspaces.com/one-piece/OP01/OP01-025_EN.webp");
        product("Trafalgar Law",             "Ultra Rare",   "The Surgeon of Death who possesses the all-powerful Op-Op Devil Fruit.",                "14.99", onePiece, "https://limitlesstcg.nyc3.cdn.digitaloceanspaces.com/one-piece/OP05/OP05-027_EN.webp");
        product("Donquixote Doflamingo",     "Ultra Rare",   "Former Warlord of the Sea and king of Dressrosa, wielder of the String-String Fruit.",  "12.99", onePiece, "https://limitlesstcg.nyc3.cdn.digitaloceanspaces.com/one-piece/OP05/OP05-028_EN.webp");
        product("Monkey D. Garp",            "Secret Rare",  "The Hero of the Marines and grandfather of Luffy, one of the most powerful figures.",   "19.99", onePiece, "https://limitlesstcg.nyc3.cdn.digitaloceanspaces.com/one-piece/OP05/OP05-054_EN.webp");
    }

    private Category save(String name) {
        var c = new Category();
        c.setName(name);
        return categoryRepository.save(c);
    }

    private void product(String name, String rarity, String desc, String price, Category cat, String imageUrl) {
        var p = new Product();
        p.setName(name);
        p.setBrand(rarity);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(price));
        p.setCategory(cat);
        p.setImageUrl(imageUrl);
        productRepository.save(p);
    }
}

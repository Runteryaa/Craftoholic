import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ReadVanillaRecipe {
    public static void main(String[] args) throws Exception {
        String[] paths = {
            "data/minecraft/advancements/recipes/food/bread.json",
            "data/minecraft/advancement/recipes/food/bread.json",
            "data/minecraft/advancements/recipes/misc/charcoal.json",
            "data/minecraft/advancement/recipes/misc/charcoal.json"
        };
        for (String p : paths) {
            try (InputStream in = ReadVanillaRecipe.class.getClassLoader().getResourceAsStream(p)) {
                if (in != null) {
                    System.out.println("FOUND: " + p);
                    System.out.println(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                    return;
                }
            }
        }
        System.out.println("Could not find vanilla advancements in classpath!");
    }
}

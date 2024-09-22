package dev.gyongyosi.dbm.spigot.language;

import dev.gyongyosi.dbm.api.language.LanguageRecord;
import dev.gyongyosi.dbm.main.language.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.serializer.AnchorGenerator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class GenerateLanguage {
    public static void main(String[] args) throws IOException {
        if (args.length == 0)
            throw new IllegalArgumentException();

        var list = new ArrayList<LanguageRecord>();

        list.addAll(Arrays.asList(LanguageTextEnum.values()));
        list.addAll(Arrays.asList(OnboardingLanguageTextEnum.values()));
        list.addAll(Arrays.asList(WorldObjectLanguageTextEnum.values()));
        list.addAll(Arrays.asList(ItemLanguageTextEnum.values()));
        list.addAll(Arrays.asList(PerkLanguageTextEnum.values()));
        list.addAll(Arrays.asList(StatusEffectLanguageTextEnum.values()));
        list.addAll(Arrays.asList(SpigotLanguageTextEnum.values()));
        list.sort(Comparator.comparing(LanguageRecord::getPath));
        var mc = new YamlConfiguration();

        list.forEach(r -> mc.set(r.getPath(), r.getDefaultText()));

        mc.setComments("core", List.of("This is an auto-generated file, every modification will be lost!"));

        for (String path : Arrays.asList(args)) {
            mc.save(path);
        }

    }

    class AnchorGen implements AnchorGenerator {

        @Override
        public String nextAnchor(Node node) {
            return null;
        }
    }
}

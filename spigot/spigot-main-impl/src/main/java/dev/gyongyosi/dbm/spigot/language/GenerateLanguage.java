package dev.gyongyosi.dbm.spigot.language;

import dev.gyongyosi.dbm.api.language.LanguageRecord;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.main.language.ItemLanguageTextEnum;
import dev.gyongyosi.dbm.main.language.PerkLanguageTextEnum;
import dev.gyongyosi.dbm.main.language.StatusEffectLanguageTextEnum;
import dev.gyongyosi.dbm.main.language.WorldObjectLanguageTextEnum;
import org.bukkit.configuration.file.YamlConfiguration;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.serializer.AnchorGenerator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

public class GenerateLanguage {
    public static void main(String[] args) throws IOException {
        if (args.length != 1)
            throw new IllegalArgumentException();
        System.out.println("Generating language file to: " + args[0]);
        var list = new ArrayList<LanguageRecord>();

        list.addAll(Arrays.asList(LanguageTextEnum.values()));
        list.addAll(Arrays.asList(WorldObjectLanguageTextEnum.values()));
        list.addAll(Arrays.asList(ItemLanguageTextEnum.values()));
        list.addAll(Arrays.asList(PerkLanguageTextEnum.values()));
        list.addAll(Arrays.asList(StatusEffectLanguageTextEnum.values()));
        list.addAll(Arrays.asList(SpigotLanguageTextEnum.values()));
        list.sort(Comparator.comparing(LanguageRecord::getPath));
        var mc = new YamlConfiguration();

        list.forEach(r -> mc.set(r.getPath(), r.getDefaultText()));

        mc.save(args[0]);
    }

    class AnchorGen implements AnchorGenerator {

        @Override
        public String nextAnchor(Node node) {
            return null;
        }
    }
}

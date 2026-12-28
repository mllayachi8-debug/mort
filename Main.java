package mac;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.*;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.*;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.*;

public class Main extends JavaPlugin implements Listener {
    record Mort(String id, int pts, String nom, String icone, String aide) {}
    private final Map<String, Mort> morts = new LinkedHashMap<>();

    private static final String DONNEES = """
chute|1|Chute|FEATHER|Meurs d'une chute.
noyade|1|Noyade|WATER_BUCKET|Reste sous l'eau sans air.
cactus|1|Cactus|CACTUS|Pique-toi à mort sur un cactus.
froid|1|Froid|POWDER_SNOW_BUCKET|Gèle dans la neige poudreuse.
phantom|1|Phantom|PHANTOM_SPAWN_EGG|Sois tué par un phantom.
loup|1|Loup|WOLF_SPAWN_EGG|Sois tué par un loup.
perle|1|Perle de l'End|ENDER_PEARL|Meurs en utilisant une perle.
araignee|1|Araignée venimeuse|CAVE_SPIDER_SPAWN_EGG|Sois tué par une araignée venimeuse.
brute|1|Piglin brute|PIGLIN_BRUTE_SPAWN_EGG|Sois tué par un piglin brute.
blaze|1|Blaze|BLAZE_SPAWN_EGG|Sois tué par un blaze.
slime|1|Slime|SLIME_SPAWN_EGG|Sois tué par un slime.
lave|1|Lave|LAVA_BUCKET|Meurs dans la lave.
zombie|1|Zombie|ZOMBIE_HEAD|N'importe quel zombie.
suffocation|1|Suffocation|SAND|Étouffe dans un bloc.
foudre|1|Foudre|LIGHTNING_ROD|Sois frappé par la foudre.
lance|1|Lance|IRON_SPEAR|Sois tué par un mob armé d'une lance.
enclume|1|Enclume|ANVIL|Une enclume sur la tête.
globe|1|Poisson-globe|PUFFERFISH|Sois tué par un poisson-globe.
echelle|1|Échelle|LADDER|Tombe d'une échelle.
vide|1|Le vide|ENDER_EYE|Tombe dans le vide.
tnt|1|TNT|TNT|Explose avec de la TNT.
magma|1|Magma|MAGMA_BLOCK|Brûle sur un bloc de magma.
golem|1|Golem de fer|IRON_GOLEM_SPAWN_EGG|Sois tué par un golem de fer.
abeille|2|Abeille|BEE_SPAWN_EGG|Meurs d'une piqûre d'abeille.
baies|2|Baies|SWEET_BERRIES|Meurs dans un buisson de baies.
fleche|2|Ta propre flèche|ARROW|Tue-toi avec ta flèche.
stalactite|2|Spéléothème|POINTED_DRIPSTONE|Une stalactite sur la tête.
lit|2|Lit explosif|RED_BED|Fais exploser un lit.
elytres|2|Élytres|ELYTRA|Fonce dans un mur en volant.
cristal|2|Cristal de l'End|END_CRYSTAL|Explose avec un cristal.
lama|2|Lama|LLAMA_SPAWN_EGG|Sois tué par un lama.
wagonnet|2|Wagonnet à TNT|TNT_MINECART|Explose avec un wagonnet.
pillard|2|Pillard|PILLAGER_SPAWN_EGG|Sois tué par un pillard.
panda|2|Panda|PANDA_SPAWN_EGG|Sois tué par un panda.
endermite|2|Endermite|ENDERMITE_SPAWN_EGG|Sois tué par une endermite.
silverfish|2|Silverfish|SILVERFISH_SPAWN_EGG|Sois tué par un silverfish.
chevre|2|Chèvre|GOAT_SPAWN_EGG|Sois tué par une chèvre.
dauphin|2|Dauphin|DOLPHIN_SPAWN_EGG|Sois tué par un dauphin.
shulker|2|Shulker|SHULKER_SPAWN_EGG|Sois tué par un shulker.
souffle|2|Souffle du dragon|DRAGON_BREATH|Reste dans le souffle violet.
trident|2|Trident|TRIDENT|Sois tué par un trident.
dragon|3|Ender Dragon|DRAGON_HEAD|Sois tué par le dragon.
guardian|3|Guardian|GUARDIAN_SPAWN_EGG|Sois tué par un guardian.
warden|3|Warden|WARDEN_SPAWN_EGG|Sois tué par le Warden.
evocateur|3|Évocateur|EVOKER_SPAWN_EGG|Sois tué par un évocateur.
breeze|3|Breeze|BREEZE_SPAWN_EGG|Sois tué par un breeze.
grandechute|3|Le grand saut|BEDROCK|Tombe de la couche 320 jusqu'à la bedrock.
temple|3|Piège du désert|CHISELED_SANDSTONE|La TNT d'un temple du désert.
soupe|3|Soupe de décomposition|SUSPICIOUS_STEW|Soupe suspecte à la rose de Wither.
vex|3|Vex|VEX_SPAWN_EGG|Sois tué par un vex.
zvillageois|3|Zombie villageois|ZOMBIE_VILLAGER_SPAWN_EGG|Sois tué par un zombie villageois.
wither|5|Wither|WITHER_SKELETON_SKULL|Sois tué par le Wither.
charge|5|Creeper chargé|CREEPER_HEAD|Explose avec un creeper chargé.
faim|5|Faim|ROTTEN_FLESH|Meurs de faim (difficulté Difficile).
epines|5|Épines|DIAMOND_CHESTPLATE|Meurs à cause d'une armure à épines.
netherite|5|Zombie en netherite|NETHERITE_CHESTPLATE|Zombie avec armure complète en netherite.
""";

    private static final String[][] ULTIMES = {
        {"Bébé zombie", "Tombe dans le vide de l'End, poussé par un bébé zombie."},
        {"Breeze", "Tombe dans le vide de l'End, poussé par un breeze."},
        {"Cube de magma", "Tombe dans le vide de l'End, poussé par un cube de magma."},
        {"Creeper", "Tombe dans le vide de l'End à cause d'une explosion de creeper."}
    };

    private File fichier;
    private YamlConfiguration data;
    private final Map<UUID, Entity> agresseur = new HashMap<>();
    private final Map<UUID, Long> agresseurA = new HashMap<>();
    private final Map<UUID, Long> soupe = new HashMap<>();
    private final Map<UUID, Long> echelle = new HashMap<>();
    private final Map<UUID, Double> sommet = new HashMap<>();
    private final Map<UUID, List<Mort>> annonces = new HashMap<>();
    private long tick;

    static class Menu implements InventoryHolder {
        Inventory inv;
        public Inventory getInventory() { return inv; }
    }

    @Override
    public void onEnable() {
        for (String ligne : DONNEES.strip().split("\n")) {
            String[] c = ligne.strip().split("\\|");
            morts.put(c[0], new Mort(c[0], Integer.parseInt(c[1]), c[2], c[3], c[4]));
        }
        getDataFolder().mkdirs();
        fichier = new File(getDataFolder(), "data.yml");
        data = YamlConfiguration.loadConfiguration(fichier);
        getServer().getPluginManager().registerEvents(this, this);
        registerCommand("morts", new BasicCommand() {
            public void execute(CommandSourceStack s, String[] a) {
                if (s.getSender() instanceof Player p) ouvrir(p, a.length > 0 ? a[0] : "1");
            }
        });
        Bukkit.getScheduler().runTaskTimer(this, this::calendrier, 20L, 100L);
        Bukkit.getScheduler().runTaskTimer(this, () -> tick++, 1L, 1L);
    }

    private void sauver() {
        try { data.save(fichier); } catch (IOException e) { getLogger().severe(e.getMessage()); }
    }

    // ---------- Menus ----------
    private static Component txt(String s, TextColor c) {
        return Component.text(s, c).decoration(TextDecoration.ITALIC, false);
    }

    private static TextColor couleur(int pts) {
        return switch (pts) {
            case 1 -> NamedTextColor.GREEN;
            case 2 -> NamedTextColor.YELLOW;
            case 3 -> TextColor.color(0xFF8800);
            case 5 -> NamedTextColor.RED;
            default -> NamedTextColor.DARK_PURPLE;
        };
    }

    private static ItemStack objet(String materiau, Component nom, List<Component> lore, boolean brille) {
        Material m = Material.matchMaterial(materiau);
        ItemStack it = new ItemStack(m == null ? Material.PAPER : m);
        ItemMeta meta = it.getItemMeta();
        meta.displayName(nom);
        meta.lore(lore);
        if (brille) meta.setEnchantmentGlintOverride(true);
        meta.addItemFlags(ItemFlag.values());
        it.setItemMeta(meta);
        return it;
    }

    private ItemStack carte(Mort m, Player p) {
        String par = data.getString("pris." + m.id());
        boolean moi = p.getUniqueId().toString().equals(par);
        List<Component> lore = new ArrayList<>();
        lore.add(txt(m.aide(), NamedTextColor.GRAY));
        lore.add(txt("+" + m.pts() + " point(s)", couleur(m.pts())));
        lore.add(Component.empty());
        if (par == null) lore.add(txt("◇ Disponible", NamedTextColor.WHITE));
        else if (moi) lore.add(txt("✔ Volée par toi", NamedTextColor.GREEN));
        else lore.add(txt("✖ Volée par quelqu'un", NamedTextColor.DARK_GRAY));
        return objet(m.icone(), txt(m.nom(), couleur(m.pts())), lore, moi);
    }

    private void ouvrir(Player p, String page) {
        Menu h = new Menu();
        String titre = switch (page) {
            case "2" -> "Morts à 2 points";
            case "3" -> "Morts à 3 points";
            case "5" -> "Morts à 5 points";
            case "25" -> "La mort ultime";
            case "moi" -> "Mes points";
            default -> "Morts à 1 point";
        };
        h.inv = Bukkit.createInventory(h, 54, txt("☠ " + titre, NamedTextColor.DARK_GRAY));
        String vitre = switch (page) {
            case "2" -> "YELLOW"; case "3" -> "ORANGE"; case "5" -> "RED";
            case "25" -> "PURPLE"; case "moi" -> "LIGHT_BLUE"; default -> "LIME";
        };
        ItemStack fond = objet(vitre + "_STAINED_GLASS_PANE", Component.text(" "), List.of(), false);
        for (int i = 0; i < 54; i++)
            if (i < 9 || i >= 45 || i % 9 == 0 || i % 9 == 8) h.inv.setItem(i, fond);
        onglet(h.inv, 1, "LIME_WOOL", "1 point", 1);
        onglet(h.inv, 2, "YELLOW_WOOL", "2 points", 2);
        onglet(h.inv, 3, "ORANGE_WOOL", "3 points", 3);
        onglet(h.inv, 5, "RED_WOOL", "5 points", 5);
        onglet(h.inv, 6, "PURPLE_WOOL", "Mort ultime", 25);
        h.inv.setItem(7, objet("NETHER_STAR", txt("Mes points", NamedTextColor.AQUA), List.of(), false));

        if (page.equals("moi")) {
            int total = data.getInt("points." + p.getUniqueId());
            h.inv.setItem(13, objet("NETHER_STAR", txt("★ TU AS " + total + " POINTS ★", NamedTextColor.GOLD),
                    List.of(txt("Toi seul peux voir ceci.", NamedTextColor.GRAY)), true));
            int i = 0;
            List<Mort> miennes = new ArrayList<>(morts.values());
            miennes.removeIf(m -> !p.getUniqueId().toString().equals(data.getString("pris." + m.id())));
            int[] cases = {19,20,21,22,23,24,25,28,29,30,31,32,33,34,37,38,39,40,41,42,43};
            for (Mort m : miennes) if (i < cases.length) h.inv.setItem(cases[i++], carte(m, p));
            if (data.getString("pris.ultime", "").equals(p.getUniqueId().toString()))
                h.inv.setItem(4, ultime(p));
        } else if (page.equals("25")) {
            h.inv.setItem(22, ultime(p));
        } else {
            int pts = page.equals("2") ? 2 : page.equals("3") ? 3 : page.equals("5") ? 5 : 1;
            int slot = 10;
            for (Mort m : morts.values()) {
                if (m.pts() != pts) continue;
                if (slot % 9 == 8) slot += 2;
                if (slot < 45) h.inv.setItem(slot++, carte(m, p));
            }
        }
        p.openInventory(h.inv);
        p.playSound(p.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1f, 1f);
    }

    private void onglet(Inventory inv, int slot, String mat, String nom, int pts) {
        inv.setItem(slot, objet(mat, txt(nom, couleur(pts)), List.of(txt("Clique pour voir", NamedTextColor.GRAY)), false));
    }

    private ItemStack ultime(Player p) {
        if (!data.contains("ultime"))
            return objet("ENDER_CHEST", txt("??? (25 points)", NamedTextColor.DARK_PURPLE),
                    List.of(txt("Secret révélé au jour 70", NamedTextColor.LIGHT_PURPLE)), true);
        String[] u = ULTIMES[data.getInt("ultime")];
        String par = data.getString("pris.ultime");
        String etat = par == null ? "◇ Disponible" : par.equals(p.getUniqueId().toString()) ? "✔ Volée par toi" : "✖ Volée par quelqu'un";
        return objet("END_STONE", txt("Mort ultime : " + u[0], NamedTextColor.DARK_PURPLE),
                List.of(txt(u[1], NamedTextColor.GRAY), txt("+25 points", NamedTextColor.LIGHT_PURPLE), txt(etat, NamedTextColor.WHITE)), true);
    }

    @EventHandler
    public void clic(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof Menu)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p) || e.getClickedInventory() != e.getView().getTopInventory()) return;
        String page = switch (e.getSlot()) {
            case 1 -> "1"; case 2 -> "2"; case 3 -> "3"; case 5 -> "5"; case 6 -> "25"; case 7 -> "moi"; default -> null;
        };
        if (page != null) Bukkit.getScheduler().runTask(this, () -> ouvrir(p, page));
    }

    @EventHandler
    public void glisser(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof Menu) e.setCancelled(true);
    }

    // ---------- Suivi ----------
    @EventHandler(ignoreCancelled = true)
    public void frappe(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        Entity source = e.getDamageSource().getCausingEntity();
        if (source == null) source = e.getDamager();
        if (source.equals(p)) return;
        agresseur.put(p.getUniqueId(), source);
        agresseurA.put(p.getUniqueId(), tick);
    }

    @EventHandler
    public void manger(PlayerItemConsumeEvent e) {
        if (e.getItem().getItemMeta() instanceof SuspiciousStewMeta s
                && s.getCustomEffects().stream().anyMatch(f -> f.getType().equals(PotionEffectType.WITHER)))
            soupe.put(e.getPlayer().getUniqueId(), tick + 240);
    }

    @EventHandler
    @SuppressWarnings("deprecation")
    public void bouger(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        UUID u = p.getUniqueId();
        Block b = e.getTo().getBlock();
        if (b.getType() == Material.LADDER) echelle.put(u, tick);
        if (p.isOnGround() || b.getType() == Material.LADDER || b.isLiquid()) {
            // petit délai : les dégâts de chute arrivent au moment de l'atterrissage
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (!p.isDead() && p.isOnGround()) {
                    sommet.remove(u);
                    if (p.getLocation().getBlock().getType() != Material.LADDER) echelle.remove(u);
                }
            }, 5L);
        } else {
            sommet.merge(u, Math.max(e.getFrom().getY(), e.getTo().getY()), Math::max);
        }
    }

    @EventHandler
    public void teleport(PlayerTeleportEvent e) {
        sommet.remove(e.getPlayer().getUniqueId());
        echelle.remove(e.getPlayer().getUniqueId());
    }

    // ---------- Morts ----------
    @EventHandler
    public void mort(PlayerDeathEvent e) {
        Player p = e.getPlayer();
        UUID u = p.getUniqueId();
        e.deathMessage(null);
        data.set("noms." + u, p.getName());

        DamageSource src = e.getDamageSource();
        Entity cause = src.getCausingEntity();
        Entity direct = src.getDirectEntity();
        String type = src.getDamageType().getKey().getKey();
        Entity recent = tick - agresseurA.getOrDefault(u, -1000L) <= 200 ? agresseur.get(u) : null;

        Player tueur = cause instanceof Player c && !c.equals(p) ? c : p.getKiller();
        if (tueur != null && !tueur.equals(p) && !type.equals("thorns")) {
            joueurTue(tueur, p);
        } else {
            if (!verifierUltime(p, type, cause, recent)) attribuer(p, candidats(p, type, cause, direct));
        }
        agresseur.remove(u);
        soupe.remove(u);
        sommet.remove(u);
        echelle.remove(u);
        sauver();
    }

    private void ajouter(UUID u, int n) {
        data.set("points." + u, data.getInt("points." + u) + n);
    }

    private void joueurTue(Player tueur, Player victime) {
        data.set("noms." + tueur.getUniqueId(), tueur.getName());
        if (victime.getUniqueId().toString().equals(data.getString("chef"))) {
            ajouter(tueur.getUniqueId(), 5);
            ajouter(victime.getUniqueId(), -5);
            tueur.sendMessage(txt("Tu as volé 5 points au premier !", NamedTextColor.GOLD));
            victime.sendMessage(txt("On t'a volé 5 points.", NamedTextColor.RED));
            tueur.playSound(tueur.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 0.7f);
        } else {
            ajouter(victime.getUniqueId(), -1);
            victime.sendMessage(txt("Un joueur t'a tué : -1 point.", NamedTextColor.RED));
        }
    }

    private Set<String> candidats(Player p, String type, Entity cause, Entity direct) {
        Set<String> c = new HashSet<>();
        switch (type) {
            case "fall" -> {
                c.add("chute");
                if (echelle.containsKey(p.getUniqueId())) c.add("echelle");
                if (p.getWorld().getEnvironment() == World.Environment.NORMAL
                        && sommet.getOrDefault(p.getUniqueId(), 0.0) >= 319 && p.getLocation().getY() <= -59)
                    c.add("grandechute");
            }
            case "drown" -> c.add("noyade");
            case "cactus" -> c.add("cactus");
            case "freeze" -> c.add("froid");
            case "ender_pearl" -> c.add("perle");
            case "lava" -> c.add("lave");
            case "in_wall" -> c.add("suffocation");
            case "lightning_bolt" -> c.add("foudre");
            case "falling_anvil" -> c.add("enclume");
            case "out_of_world" -> c.add("vide");
            case "hot_floor" -> c.add("magma");
            case "sweet_berry_bush" -> c.add("baies");
            case "falling_stalactite" -> c.add("stalactite");
            case "bad_respawn_point" -> c.add("lit");
            case "fly_into_wall" -> c.add("elytres");
            case "starve" -> c.add("faim");
            case "thorns" -> c.add("epines");
            case "dragon_breath" -> c.add("souffle");
            case "spear" -> { if (cause instanceof Mob) c.add("lance"); }
            case "wither" -> {
                if (soupe.getOrDefault(p.getUniqueId(), 0L) >= tick) c.add("soupe");
            }
            default -> {}
        }
        if (direct instanceof TNTPrimed t) {
            c.add("tnt");
            if (dansTemple(t.getOrigin())) c.add("temple");
        }
        if (direct instanceof ExplosiveMinecart) c.add("wagonnet");
        if (direct instanceof EnderCrystal) c.add("cristal");
        if (direct instanceof Trident) c.add("trident");
        else if (direct instanceof AbstractArrow && p.equals(cause)) c.add("fleche");

        if (cause instanceof Mob m && m.getEquipment() != null
                && m.getEquipment().getItemInMainHand().getType().name().endsWith("_SPEAR")) c.add("lance");
        if (cause instanceof Phantom) c.add("phantom");
        if (cause instanceof Wolf) c.add("loup");
        if (cause instanceof CaveSpider) c.add("araignee");
        if (cause instanceof PiglinBrute) c.add("brute");
        if (cause instanceof Blaze) c.add("blaze");
        if (cause instanceof MagmaCube) { /* pas un slime */ }
        else if (cause instanceof Slime) c.add("slime");
        if (cause instanceof Zombie z) {
            c.add("zombie");
            if (z instanceof ZombieVillager) c.add("zvillageois");
            if (netherite(z)) c.add("netherite");
        }
        if (cause instanceof PufferFish) c.add("globe");
        if (cause instanceof IronGolem) c.add("golem");
        if (cause instanceof Bee) c.add("abeille");
        if (cause instanceof Llama) c.add("lama");
        if (cause instanceof Pillager) c.add("pillard");
        if (cause instanceof Panda) c.add("panda");
        if (cause instanceof Endermite) c.add("endermite");
        if (cause instanceof Silverfish) c.add("silverfish");
        if (cause instanceof Goat) c.add("chevre");
        if (cause instanceof Dolphin) c.add("dauphin");
        if (cause instanceof Shulker) c.add("shulker");
        if (cause instanceof EnderDragon && !type.equals("dragon_breath")) c.add("dragon");
        if (cause instanceof Guardian) c.add("guardian");
        if (cause instanceof Warden) c.add("warden");
        if (cause instanceof Evoker) c.add("evocateur");
        if (cause instanceof Breeze) c.add("breeze");
        if (cause instanceof Vex) c.add("vex");
        if (cause instanceof Wither) c.add("wither");
        if (cause instanceof Creeper cr && cr.isPowered()) c.add("charge");
        return c;
    }

    private boolean netherite(Zombie z) {
        if (z.getEquipment() == null) return false;
        for (ItemStack i : z.getEquipment().getArmorContents())
            if (i == null || !i.getType().name().startsWith("NETHERITE_")) return false;
        return true;
    }

    private boolean dansTemple(Location l) {
        if (l == null) return false;
        return l.getChunk().getStructures(Structure.DESERT_PYRAMID).stream()
                .anyMatch(s -> s.getBoundingBox().contains(l.toVector()));
    }

    /** Une mort = un seul défi : le plus rare encore disponible. */
    private void attribuer(Player p, Set<String> ids) {
        ids.stream().map(morts::get).filter(m -> !data.contains("pris." + m.id()))
                .max(Comparator.<Mort>comparingInt(Mort::pts)
                        .thenComparingInt(m -> m.id().equals("chute") || m.id().equals("zombie") ? 0 : 1))
                .ifPresent(m -> {
                    data.set("pris." + m.id(), p.getUniqueId().toString());
                    ajouter(p.getUniqueId(), m.pts());
                    annonces.computeIfAbsent(p.getUniqueId(), k -> new ArrayList<>()).add(m);
                });
    }

    private boolean verifierUltime(Player p, String type, Entity cause, Entity recent) {
        if (!data.contains("ultime") || data.contains("pris.ultime")) return false;
        if (!type.equals("out_of_world") || p.getWorld().getEnvironment() != World.Environment.THE_END) return false;
        Entity a = cause != null ? cause : recent;
        boolean ok = switch (data.getInt("ultime")) {
            case 0 -> a instanceof Zombie z && !z.isAdult();
            case 1 -> a instanceof Breeze;
            case 2 -> a instanceof MagmaCube;
            default -> a instanceof Creeper;
        };
        if (!ok) return false;
        data.set("pris.ultime", p.getUniqueId().toString());
        ajouter(p.getUniqueId(), 25);
        annonces.computeIfAbsent(p.getUniqueId(), k -> new ArrayList<>())
                .add(new Mort("ultime", 25, "MORT ULTIME", "END_STONE", ""));
        return true;
    }

    @EventHandler
    public void reapparait(PlayerRespawnEvent e) {
        Bukkit.getScheduler().runTaskLater(this, () -> annoncer(e.getPlayer()), 15L);
    }

    @EventHandler
    public void arrive(PlayerJoinEvent e) {
        data.set("noms." + e.getPlayer().getUniqueId(), e.getPlayer().getName());
        sauver();
        Bukkit.getScheduler().runTaskLater(this, () -> { if (!e.getPlayer().isDead()) annoncer(e.getPlayer()); }, 40L);
    }

    /** Visible uniquement par le joueur concerné. */
    private void annoncer(Player p) {
        List<Mort> liste = annonces.remove(p.getUniqueId());
        if (liste == null) return;
        for (Mort m : liste) {
            Component grand = txt(m.nom(), couleur(m.pts())).decorate(TextDecoration.BOLD);
            Component petit = txt("Mort volée : +" + m.pts() + " point(s)", couleur(m.pts()));
            Title.Times temps = Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(1 + Math.min(m.pts(), 6)), Duration.ofMillis(700));
            Sound son;
            switch (m.pts()) {
                case 1 -> { p.sendActionBar(grand.append(txt("  +1", couleur(1)))); son = Sound.ENTITY_EXPERIENCE_ORB_PICKUP; }
                case 2 -> { p.showTitle(Title.title(Component.empty(), grand, temps)); son = Sound.ENTITY_PLAYER_LEVELUP; }
                case 3 -> { p.showTitle(Title.title(grand, petit, temps)); son = Sound.BLOCK_BEACON_ACTIVATE; }
                case 5 -> { p.showTitle(Title.title(txt("☠ ", couleur(5)).append(grand).append(txt(" ☠", couleur(5))), petit, temps)); son = Sound.UI_TOAST_CHALLENGE_COMPLETE; }
                default -> { p.showTitle(Title.title(txt("✦ MORT ULTIME ✦", couleur(25)).decorate(TextDecoration.BOLD), petit, temps)); son = Sound.ENTITY_ENDER_DRAGON_DEATH; }
            }
            p.playSound(p.getLocation(), son, 1f, 1f);
            p.sendMessage(txt("✔ " + m.nom() + " : +" + m.pts() + " point(s)", couleur(m.pts())));
        }
    }

    @EventHandler
    public void progres(PlayerAdvancementDoneEvent e) {
        e.message(null);
    }

    // ---------- Jours ----------
    private void calendrier() {
        long jour = Bukkit.getWorlds().get(0).getFullTime() / 24000L;
        if (jour >= 70 && !data.contains("ultime")) {
            data.set("ultime", new Random().nextInt(ULTIMES.length));
            sauver();
            String desc = ULTIMES[data.getInt("ultime")][1];
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.showTitle(Title.title(txt("JOUR 70", NamedTextColor.DARK_PURPLE), txt("La mort ultime est révélée", NamedTextColor.LIGHT_PURPLE)));
                p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 1f, 0.8f);
            }
            Bukkit.broadcast(txt("✦ MORT ULTIME (25 points) : " + desc, NamedTextColor.LIGHT_PURPLE));
        }

        if (jour / 10 > data.getLong("periode")) {
            data.set("periode", jour / 10);
            data.set("jourClassement", jour);
            List<Map.Entry<String, Integer>> top = classement();
            boolean seul = !top.isEmpty() && (top.size() == 1 || top.get(0).getValue() > top.get(1).getValue());
            data.set("chef", seul ? top.get(0).getKey() : null);
            sauver();
            Bukkit.broadcast(txt("★ Jour " + jour + " : le classement est affiché à droite !", NamedTextColor.GOLD));
        }

        Scoreboard sb = Bukkit.getScoreboardManager().getMainScoreboard();
        Objective o = sb.getObjective("mac_top");
        boolean visible = data.contains("jourClassement") && data.getLong("jourClassement") == jour;
        if (!visible) {
            if (o != null) o.unregister();
        } else if (o == null) {
            o = sb.registerNewObjective("mac_top", Criteria.DUMMY, txt("★ Classement ★", NamedTextColor.GOLD));
            o.setDisplaySlot(DisplaySlot.SIDEBAR);
            for (var en : classement())
                o.getScore(data.getString("noms." + en.getKey(), "?")).setScore(en.getValue());
        }
    }

    private List<Map.Entry<String, Integer>> classement() {
        Map<String, Integer> m = new HashMap<>();
        var noms = data.getConfigurationSection("noms");
        if (noms != null) for (String u : noms.getKeys(false)) m.put(u, data.getInt("points." + u));
        List<Map.Entry<String, Integer>> l = new ArrayList<>(m.entrySet());
        l.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
        return l;
    }
}

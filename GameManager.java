import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

class Skill implements Serializable {
    private static final long serialVersionUID = 1L; // 序列化版本号，保证版本兼容
    private final String name;
    private final int baseDamage;
    private final double levelUpMultiplier;
    private final int energyCost;
    private int level = 1;
    private double damageMultiplier = 1.0;

    public Skill(String name, int baseDamage, double levelUpMultiplier, int energyCost) {
        this.name = name;
        this.baseDamage = baseDamage;
        this.levelUpMultiplier = levelUpMultiplier;
        this.energyCost = energyCost;
    }

    public boolean levelUp() {
        if (level >= 5) {
            System.out.printf("技能【%s】已达满级（5级），无法继续升级！\n", name);
            return false;
        }
        level++;
        damageMultiplier *= levelUpMultiplier;
        System.out.printf("技能【%s】升级到%d级！当前伤害倍率：%.2f（每级提升%.0f%%）\n",
                name, level, damageMultiplier, (levelUpMultiplier - 1) * 100);
        return true;
    }

    public int calculateDamage(int characterAttack) {
        return (int) (baseDamage * damageMultiplier + characterAttack * 0.2);
    }

    public String getName() { return name; }
    public int getLevel() { return level; }
    public double getDamageMultiplier() { return damageMultiplier; }
    public int getEnergyCost() { return energyCost; }
    public double getLevelUpMultiplier() { return levelUpMultiplier; }
}

class GameCharacter implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String name;
    private final int initialMaxHp;
    private final int initialAttack;
    private final int initialDefense;
    private final int initialMaxEnergy;
    private int hp;
    private int maxHp;
    private int attack;
    private int defense;
    private int energy = 0;
    private int maxEnergy;
    private final List<Skill> skills;
    private transient Random random = new Random(); // 标记为瞬态，不参与序列化

    public GameCharacter(String name) {
        this.name = name;
        this.maxHp = 100 + random.nextInt(50);
        this.initialMaxHp = maxHp;
        this.hp = maxHp;
        this.attack = 20 + random.nextInt(15);
        this.initialAttack = attack;
        this.defense = 5 + random.nextInt(10);
        this.initialDefense = defense;
        this.maxEnergy = 5;
        this.initialMaxEnergy = maxEnergy;
        this.skills = initSkills();
    }

    private List<Skill> initSkills() {
        List<Skill> skills = new ArrayList<>();
        skills.add(new Skill("火焰冲击", 15, 1.15, 2));
        skills.add(new Skill("寒冰箭", 12, 1.25, 4));
        if (random.nextBoolean()) {
            skills.add(new Skill("雷电术", 18, 1.30, 8));
            System.out.println("恭喜！角色获得稀有技能【雷电术】！（30%升级倍率，消耗8能量）");
        }
        return skills;
    }

    public void trainMartial() {
        int deltaMaxHp = 8 + random.nextInt(7);
        maxHp += deltaMaxHp;
        int deltaAttack = 3 + random.nextInt(6);
        attack += deltaAttack;
        int deltaDefense = 2 + random.nextInt(5);
        defense += deltaDefense;
        hp = maxHp;

        System.out.println("修炼武术完成！基础属性大幅提升：");
        System.out.printf("最大血量：%d（+%d），攻击力：%d（+%d），防御力：%d（+%d）\n",
                maxHp, deltaMaxHp, attack, deltaAttack, defense, deltaDefense);
    }

    public void trainTechnique() {
        int deltaMaxEnergy = 1;
        maxEnergy = Math.min(15, maxEnergy + deltaMaxEnergy);
        hp = maxHp;

        System.out.println("修炼功法完成！能量上限提升：");
        System.out.printf("能量上限：%d（+%d）\n", maxEnergy, deltaMaxEnergy);
    }

    public boolean trainSkill(Skill targetSkill) {
        hp = maxHp;
        for (Skill skill : skills) {
            if (skill.getName().equals(targetSkill.getName())) {
                return skill.levelUp();
            }
        }
        System.out.println("未找到该技能，修炼失败！");
        return false;
    }

    public int normalAttack() {
        return attack;
    }

    public void takeDamage(int damage) {
        if (damage <= 0) {
            System.out.println("伤害值无效！");
            return;
        }
        int actualDamage = Math.max(1, damage - defense);
        hp = Math.max(0, hp - actualDamage);
        System.out.printf("受到%d点伤害！剩余血量：%d/%d\n", actualDamage, hp, maxHp);
    }

    public void heal(int amount) {
        if (amount <= 0) {
            System.out.println("恢复量无效！");
            return;
        }
        hp = Math.min(maxHp, hp + amount);
        System.out.printf("恢复%d点血量！当前血量：%d/%d\n", amount, hp, maxHp);
    }

    public void gainEnergy() {
        energy = Math.min(maxEnergy, energy + 1);
    }

    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    public int getEnergy() { return energy; }
    public int getMaxEnergy() { return maxEnergy; }
    public List<Skill> getSkills() { return new ArrayList<>(skills); }
    public void setEnergy(int energy) { this.energy = Math.max(0, Math.min(maxEnergy, energy)); }
    public int getInitialMaxHp() { return initialMaxHp; }
    public int getInitialAttack() { return initialAttack; }
    public int getInitialDefense() { return initialDefense; }
    public int getInitialMaxEnergy() { return initialMaxEnergy; }

    protected void setMaxHp(int maxHp) {
        this.maxHp = Math.max(10, maxHp);
        this.hp = this.maxHp;
    }

    protected void setAttack(int attack) {
        this.attack = Math.max(5, attack);
    }

    protected void setDefense(int defense) {
        this.defense = Math.max(1, defense);
    }

    protected void setMaxEnergy(int maxEnergy) {
        this.maxEnergy = Math.max(1, maxEnergy);
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.random = new Random(); // 恢复随机数生成器
    }
}

class NPC extends GameCharacter {
    private static final long serialVersionUID = 1L;
    private final String difficulty;
    private final GameCharacter player;

    public NPC(String difficulty, GameCharacter player) {
        super("NPC-" + difficulty);
        this.difficulty = difficulty;
        this.player = player;
        adjustAttributesByDifficulty();
    }

    private void adjustAttributesByDifficulty() {
        double baseMultiplier = switch (difficulty) {
            case "困难" -> 3.0;
            case "中等" -> 2.0;
            default -> 1.5;
        };

        boolean isPlayerStronger = (player.getMaxHp() > player.getInitialMaxHp() * 3.0) &&
                (player.getAttack() > player.getInitialAttack() * 3.0) &&
                (player.getDefense() > player.getInitialDefense() * 3.0);

        double finalMultiplier = isPlayerStronger ? switch (difficulty) {
            case "困难" -> 1.2;
            case "中等" -> 1.0;
            default -> 0.85;
        } : baseMultiplier;

        int calculatedMaxHp = (int) Math.round(
                isPlayerStronger ? player.getMaxHp() * finalMultiplier : player.getInitialMaxHp() * finalMultiplier
        );
        setMaxHp(calculatedMaxHp);

        int calculatedAttack = (int) Math.round(
                isPlayerStronger ? player.getAttack() * finalMultiplier : player.getInitialAttack() * finalMultiplier
        );
        setAttack(calculatedAttack);

        int calculatedDefense = (int) Math.round(
                isPlayerStronger ? player.getDefense() * finalMultiplier : player.getInitialDefense() * finalMultiplier
        );
        setDefense(calculatedDefense);

        int calculatedMaxEnergy = (int) Math.round(
                isPlayerStronger ? player.getMaxEnergy() * finalMultiplier : player.getInitialMaxEnergy() * finalMultiplier
        );
        setMaxEnergy(Math.min(15, calculatedMaxEnergy));

        this.setEnergy(0);

        int levelUpTimes = switch (difficulty) {
            case "困难" -> 2;
            case "中等" -> 1;
            default -> 0;
        };
        for (Skill skill : getSkills()) {
            for (int i = 0; i < levelUpTimes; i++) {
                skill.levelUp();
            }
        }
    }

    public String getDifficulty() { return difficulty; }
}

public class GameManager {
    private GameCharacter player;
    private final Scanner scanner = new Scanner(System.in);
    private final Random random = new Random();

    public void startGame() {
        System.out.println(" 你醒啦~~你已经是女孩子了（bushi） ");
        while (true) {
            System.out.println("\n 游戏菜单 ");
            if (player == null) {
                System.out.println("1. 创建/加载角色");
                System.out.println("2. 退出游戏");
                System.out.print("请选择操作（1-2）：");
            } else {
                System.out.println("1. 修炼提升");
                System.out.println("2. 对战NPC");
                System.out.println("3. 退出游戏");
                System.out.print("请选择操作（1-3）：");
            }

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("输入无效！请输入对应的整数选项。");
                continue;
            }

            if (player == null) {
                switch (choice) {
                    case 1 -> createOrLoadCharacter(); // 替换原有createCharacter方法
                    case 2 -> {
                        System.out.println("感谢游玩！下次再见～");
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("无效选择！请输入1或2。");
                }
            } else {
                switch (choice) {
                    case 1 -> trainCharacter();
                    case 2 -> battleNPC();
                    case 3 -> {
                        saveCharacter(player); // 退出前保存角色
                        System.out.println("感谢游玩！下次再见～");
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("无效选择！请输入1-3之间的整数。");
                }
            }
        }
    }

    private void createOrLoadCharacter() {
        System.out.print("请输入角色名称：");
        String name = scanner.nextLine().trim();
        while (name.isEmpty()) {
            System.out.print("角色名称不能为空！请重新输入：");
            name = scanner.nextLine().trim();
        }

        GameCharacter loadedCharacter = loadCharacter(name);
        if (loadedCharacter != null) {
            System.out.print("发现同名角色的保存数据，是否加载？（Y/N）：");
            String confirm = scanner.nextLine().trim().toUpperCase();
            if ("Y".equals(confirm)) {
                player = loadedCharacter;
                System.out.println("\n角色加载成功！");
                showCharacterInfo();
                return;
            }
        }

        if (player != null) {
            System.out.print("已存在角色【" + player.getName() + "】，是否覆盖创建？（Y/N）：");
            String confirm = scanner.nextLine().trim().toUpperCase();
            if (!"Y".equals(confirm)) {
                System.out.println("取消创建角色。");
                return;
            }
        }

        player = new GameCharacter(name);
        System.out.println("\n角色创建成功！");
        showCharacterInfo();
    }

    private void saveCharacter(GameCharacter character) {
        if (character == null) return;
        String filePath = character.getName() + ".txt";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(character);
            System.out.println(" 角色信息已保存到：" + filePath);
        } catch (IOException e) {
            System.out.println(" 保存角色失败：" + e.getMessage());
        }
    }

    private GameCharacter loadCharacter(String name) {
        String filePath = name + ".txt";
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("未找到【" + name + "】的角色保存数据，将创建新角色。");
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (GameCharacter) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println(" 加载角色失败：" + e.getMessage());
            return null;
        }
    }

    private void showCharacterInfo() {
        if (player == null) return;
        System.out.printf("\n【%s】属性详情：\n", player.getName());
        System.out.printf("血量：%d/%d（初始：%d）\n", player.getHp(), player.getMaxHp(), player.getInitialMaxHp());
        System.out.printf("攻击力：%d（初始：%d）\n", player.getAttack(), player.getInitialAttack());
        System.out.printf("防御力：%d（初始：%d）\n", player.getDefense(), player.getInitialDefense());
        System.out.printf("能量：%d/%d（初始上限：%d）\n", player.getEnergy(), player.getMaxEnergy(), player.getInitialMaxEnergy());
        System.out.println("技能列表：");
        for (Skill skill : player.getSkills()) {
            System.out.printf("- %s：等级%d，伤害倍率%.2f，每级提升%.0f%%，释放消耗%d能量\n",
                    skill.getName(), skill.getLevel(), skill.getDamageMultiplier(),
                    (skill.getLevelUpMultiplier() - 1) * 100, skill.getEnergyCost());
        }
    }

    private void trainCharacter() {
        if (player == null) {
            System.out.println("请先创建角色！");
            return;
        }

        System.out.println("\n 修炼类型选择 ");
        System.out.println("1. 修炼武术（提升基础数值：血量、攻击力、防御力）");
        System.out.println("2. 修炼功法（提升能量上限，适配高消耗技能）");
        System.out.println("3. 修炼技能（不同技能升级倍率不同，显示详情）");
        System.out.print("请选择修炼类型（1-3）：");

        int trainChoice;
        try {
            trainChoice = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("输入无效！修炼失败。");
            showCharacterInfo();
            return;
        }

        boolean trainValid = true;
        switch (trainChoice) {
            case 1 -> player.trainMartial();
            case 2 -> player.trainTechnique();
            case 3 -> {
                List<Skill> skills = player.getSkills();
                if (skills.isEmpty()) {
                    System.out.println("没有可用技能，修炼失败！");
                    trainValid = false;
                    break;
                }
                System.out.println("\n 技能选择 ");
                for (int i = 0; i < skills.size(); i++) {
                    Skill skill = skills.get(i);
                    System.out.printf("%d. %s：等级%d，当前倍率%.2f，每级提升%.0f%%，释放消耗%d能量\n",
                            i+1, skill.getName(), skill.getLevel(), skill.getDamageMultiplier(),
                            (skill.getLevelUpMultiplier() - 1) * 100, skill.getEnergyCost());
                }
                System.out.print("请选择要修炼的技能（1-" + skills.size() + "）：");

                int skillIndex;
                try {
                    skillIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
                } catch (NumberFormatException e) {
                    System.out.println("输入无效！修炼失败。");
                    trainValid = false;
                    break;
                }

                if (skillIndex < 0 || skillIndex >= skills.size()) {
                    System.out.println("技能索引无效！修炼失败。");
                    trainValid = false;
                    break;
                }
                player.trainSkill(skills.get(skillIndex));
            }
            default -> {
                System.out.println("无效的修炼类型！修炼失败。");
                trainValid = false;
            }
        }

        if (trainValid) {
            System.out.println("\n修炼结束！");
        }
        showCharacterInfo();
    }

    private void battleNPC() {
        if (player == null) {
            System.out.println("请先创建角色！");
            return;
        }

        System.out.println("\n请选择NPC难度：");
        System.out.println("1. 简单");
        System.out.println("2. 中等");
        System.out.println("3. 困难");
        System.out.print("选择（1-3）：");

        int diffChoice;
        try {
            diffChoice = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("输入无效！默认选择简单难度。");
            diffChoice = 1;
        }

        String difficulty = switch (diffChoice) {
            case 2 -> "中等";
            case 3 -> "困难";
            default -> "简单";
        };

        NPC npc = new NPC(difficulty, player);
        System.out.println("\n===== 对战开始 =====");
        System.out.printf("对手：%s（%s难度）\n", npc.getName(), npc.getDifficulty());
        System.out.printf("敌方属性：血量%d/%d，攻击力%d，防御力%d，能量：%d/%d\n",
                npc.getHp(), npc.getMaxHp(), npc.getAttack(), npc.getDefense(),
                npc.getEnergy(), npc.getMaxEnergy());
        System.out.println("====================\n");

        boolean isPlayerTurn = random.nextBoolean();
        System.out.println("===== 先手判定 =====");
        System.out.printf("%s获得先手！\n", isPlayerTurn ? player.getName() : npc.getName());
        System.out.println("====================\n");

        while (player.getHp() > 0 && npc.getHp() > 0) {
            if (isPlayerTurn) {
                System.out.println("\n 你的回合 ");
                System.out.println("当前状态：");
                System.out.printf("己方血量：%d/%d，攻击力：%d，防御力：%d，能量：%d/%d\n",
                        player.getHp(), player.getMaxHp(), player.getAttack(), player.getDefense(),
                        player.getEnergy(), player.getMaxEnergy());
                System.out.printf("敌方血量：%d/%d，防御力：%d\n",
                        npc.getHp(), npc.getMaxHp(), npc.getDefense());

                System.out.println("\n请选择攻击方式：");
                System.out.println("1. 普通攻击 ");
                System.out.println("2. 技能攻击 ");
                System.out.print("选择：");

                int attackChoice;
                try {
                    attackChoice = Integer.parseInt(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("输入无效！默认使用普通攻击。");
                    attackChoice = 1;
                }

                int damage = 0;
                if (attackChoice == 2) {
                    List<Skill> skills = player.getSkills();
                    System.out.println("\n 选择技能 ");
                    for (int i = 0; i < skills.size(); i++) {
                        Skill skill = skills.get(i);
                        System.out.printf("%d. %s：等级%d，伤害倍率%.2f，消耗%d能量（当前剩余：%d）\n",
                                i+1, skill.getName(), skill.getLevel(), skill.getDamageMultiplier(),
                                skill.getEnergyCost(), player.getEnergy());
                    }
                    System.out.print("请选择技能（1-" + skills.size() + "）：");

                    int skillIndex = -1;
                    try {
                        skillIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
                    } catch (NumberFormatException e) {
                        System.out.println("输入无效！自动转为普通攻击。");
                        attackChoice = 1;
                    }

                    if (attackChoice == 2) {
                        if (skillIndex < 0 || skillIndex >= skills.size()) {
                            System.out.println("技能索引无效！自动转为普通攻击。");
                            attackChoice = 1;
                        } else {
                            Skill selectedSkill = skills.get(skillIndex);
                            if (player.getEnergy() < selectedSkill.getEnergyCost()) {
                                System.out.printf("能量不足！当前能量%d，该技能需消耗%d能量，自动转为普通攻击。\n",
                                        player.getEnergy(), selectedSkill.getEnergyCost());
                                attackChoice = 1;
                            } else {
                                damage = selectedSkill.calculateDamage(player.getAttack());
                                player.setEnergy(player.getEnergy() - selectedSkill.getEnergyCost());
                                System.out.printf("使用技能【%s】！消耗%d能量点，剩余能量：%d/%d\n",
                                        selectedSkill.getName(), selectedSkill.getEnergyCost(),
                                        player.getEnergy(), player.getMaxEnergy());
                            }
                        }
                    }
                }

                if (attackChoice == 1) {
                    damage = player.normalAttack();
                    System.out.println("使用普通攻击！");
                }

                System.out.printf("造成%d点伤害！\n", damage, npc.getDefense());
                npc.takeDamage(damage);
                player.gainEnergy();
                System.out.printf("获得1点能量！当前能量：%d/%d\n", player.getEnergy(), player.getMaxEnergy());

                System.out.println("\n 回合结束 ");
                System.out.printf("己方血量：%d/%d，防御力：%d，能量：%d/%d\n",
                        player.getHp(), player.getMaxHp(), player.getDefense(),
                        player.getEnergy(), player.getMaxEnergy());
                System.out.printf("敌方血量：%d/%d，防御力：%d\n",
                        npc.getHp(), npc.getMaxHp(), npc.getDefense());
                isPlayerTurn = false;
            } else {
                System.out.println("\n " + npc.getName() + "的回合 ");
                int damage;
                String attackDesc;

                List<Skill> npcSkills = npc.getSkills();
                Skill selectedSkill = npcSkills.get(random.nextInt(npcSkills.size()));
                if (npc.getEnergy() >= selectedSkill.getEnergyCost() && random.nextDouble() < 0.5) {
                    damage = selectedSkill.calculateDamage(npc.getAttack());
                    npc.setEnergy(npc.getEnergy() - selectedSkill.getEnergyCost());
                    attackDesc = String.format("使用技能【%s】（消耗%d能量，剩余%d）",
                            selectedSkill.getName(), selectedSkill.getEnergyCost(), npc.getEnergy());
                } else {
                    damage = npc.normalAttack();
                    attackDesc = "使用普通攻击";
                }

                System.out.printf("%s%s，造成%d点伤害！\n",
                        npc.getName(), attackDesc, damage, player.getDefense());
                player.takeDamage(damage);
                npc.gainEnergy();

                System.out.println("\n===== 回合结束 =====");
                System.out.printf("己方血量：%d/%d，防御力：%d，能量：%d/%d\n",
                        player.getHp(), player.getMaxHp(), player.getDefense(),
                        player.getEnergy(), player.getMaxEnergy());
                System.out.printf("敌方血量：%d/%d，防御力：%d，能量：%d/%d\n",
                        npc.getHp(), npc.getMaxHp(), npc.getDefense(),
                        npc.getEnergy(), npc.getMaxEnergy());
                isPlayerTurn = true;
            }

            if (player.getHp() <= 0 || npc.getHp() <= 0) {
                break;
            }

            System.out.println("\n按Enter键继续下回合...");
            scanner.nextLine();
        }

        System.out.println("\n战斗结束");
        boolean playerWin = player.getHp() > 0;
        if (playerWin) {
            System.out.printf(" 恭喜！%s 战胜了 %s！\n", player.getName(), npc.getName());
            int healAmount = player.getMaxHp() / 2;
            player.heal(healAmount);
        } else {
            System.out.printf(" 遗憾！%s 被 %s 击败了！\n", player.getName(), npc.getName());
        }
    }

    public static void main(String[] args) {
        GameManager game = new GameManager();
        game.startGame();
    }
}
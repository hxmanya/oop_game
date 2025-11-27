
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RPGGame {

    static int roundNumber = 0;
    static boolean bossCanAttack = true;
    static final Random random = new Random();

    public static void main(String[] args) {
        startGame();
    }

    // ---------- Игровая логика ----------

    static boolean isGameOver(Boss boss, List<Hero> heroes) {
        if (boss.getHealth() <= 0) {
            System.out.println("Heroes won!!!");
            return true;
        }
        boolean allHeroesDead = true;
        for (Hero hero : heroes) {
            if (hero.getHealth() > 0) {
                allHeroesDead = false;
                break;
            }
        }
        if (allHeroesDead) {
            System.out.println("Boss won!!!");
            return true;
        }
        return false;
    }

    static void showStatistics(Boss boss, List<Hero> heroes) {
        System.out.println("------------- ROUND " + roundNumber + " RESULTS -------------");
        System.out.println(boss);
        for (Hero hero : heroes) {
            System.out.println(hero);
        }
        System.out.println("--------------------------------------------------------\n");
    }

    static void playRound(Boss boss, List<Hero> heroes) {
        roundNumber++;
        System.out.println("\n========= ROUND " + roundNumber + " START =========");

        boss.chooseDefence(heroes);

        if (bossCanAttack) {
            System.out.println("Boss can attack this round.");
            boss.attack(heroes);
        } else {
            System.out.println("Boss is blocked this round and cannot attack!");
            // эффект Avenger только на один раунд
            bossCanAttack = true;
        }

        System.out.println("\n--- Heroes' turn ---");
        for (Hero hero : heroes) {
            if (hero.getHealth() > 0 && boss.getHealth() > 0) {
                hero.attack(boss);
                if (!hero.getAbility().equals(boss.getDefence())) {
                    hero.applySuperPower(boss, heroes);
                } else {
                    System.out.println(hero.getName() + " [" + hero.getAbility() +
                            "] could not use ability because boss defends from it, " +
                            "but basic attack still hits.");
                }
            }
        }

        showStatistics(boss, heroes);
    }

    static void startGame() {
        Boss boss = new Boss("Minotavr", 1500, 50);

        Hero warrior1 = new Warrior("Asterix", 290, 10);
        Hero warrior2 = new Warrior("Obelix", 280, 15);
        Hero magic = new Magic("Alice", 270, 5);
        Hero berserk = new Berserk("Guts", 220, 10);
        Hero doc = new Medic("Doc", 200, 5, 15);
        Hero assistant = new Medic("Junior", 300, 5, 5);
        Hero witcher = new Witcher("Julia", 350);
        Hero hacker = new Hacker("Ego", 110, 10);
        Hero gambler = new Gambler("Marat", 100, 1);
        Hero avenger = new Avenger("Aqua", 120, 10);

        List<Hero> heroes = new ArrayList<>();
        heroes.add(warrior1);
        heroes.add(doc);
        heroes.add(warrior2);
        heroes.add(magic);
        heroes.add(berserk);
        heroes.add(assistant);
        heroes.add(witcher);
        heroes.add(hacker);
        heroes.add(gambler);
        heroes.add(avenger);

        System.out.println("Initial state:");
        showStatistics(boss, heroes);

        while (!isGameOver(boss, heroes)) {
            playRound(boss, heroes);
        }
    }
}

// ---------- Базовые сущности ----------

abstract class GameEntity {
    private String name;
    private int health;
    private int damage;

    public GameEntity(String name, int health, int damage) {
        this.name = name;
        this.health = health;
        this.damage = damage;
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int value) {
        this.health = Math.max(0, value);
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int value) {
        this.damage = value;
    }

    @Override
    public String toString() {
        return name + " health: " + health + " damage: " + damage;
    }
}

class Boss extends GameEntity {
    private String defence;

    public Boss(String name, int health, int damage) {
        super(name, health, damage);
    }

    public void chooseDefence(List<Hero> heroes) {
        Hero randomHero = heroes.get(RPGGame.random.nextInt(heroes.size()));
        defence = randomHero.getAbility();
        System.out.println("\nBoss chooses defence against ability: " + defence +
                " (based on hero " + randomHero.getName() + ")");
    }

    public void attack(List<Hero> heroes) {
        System.out.println("\n--- Boss attack phase ---");
        for (Hero hero : heroes) {
            if (hero.getHealth() > 0) {
                int fullDamage = getDamage();
                if (hero instanceof Berserk && !hero.getAbility().equals(defence)) {
                    int[] options = {5, 10, 15, 20};
                    int blocked = options[RPGGame.random.nextInt(options.length)];
                    Berserk b = (Berserk) hero;
                    b.setBlockedDamage(blocked);
                    int taken = fullDamage - blocked;
                    hero.setHealth(hero.getHealth() - taken);
                    System.out.println("Boss hits Berserk " + hero.getName()
                            + " for " + fullDamage + " (blocked " + blocked
                            + ", received " + taken + ").");
                } else {
                    hero.setHealth(hero.getHealth() - fullDamage);
                    System.out.println("Boss hits " + hero.getName()
                            + " for " + fullDamage + ".");
                }
            }
        }
    }

    public String getDefence() {
        return defence;
    }

    @Override
    public String toString() {
        return "BOSS " + super.toString() + " defence: " + defence;
    }
}

abstract class Hero extends GameEntity {
    private String ability;

    public Hero(String name, int health, int damage, String ability) {
        super(name, health, damage);
        this.ability = ability;
    }

    public String getAbility() {
        return ability;
    }

    public abstract void applySuperPower(Boss boss, List<Hero> heroes);

    public void attack(Boss boss) {
        int dmg = getDamage();
        boss.setHealth(boss.getHealth() - dmg);
        System.out.println(getName() + " [" + getAbility() + "] hits boss for " + dmg + ".");
    }

    @Override
    public String toString() {
        return getName() + " [" + ability + "] health: " + getHealth() +
                " damage: " + getDamage();
    }
}

// ---------- Конкретные герои ----------

class Warrior extends Hero {
    public Warrior(String name, int health, int damage) {
        super(name, health, damage, "CRITICAL_DAMAGE");
    }

    @Override
    public void applySuperPower(Boss boss, List<Hero> heroes) {
        int coeff = 2 + RPGGame.random.nextInt(4); // 2..5
        int dmg = coeff * getDamage();
        boss.setHealth(boss.getHealth() - dmg);
        System.out.println("Warrior " + getName() + " uses CRITICAL_DAMAGE and hits for " + dmg + ".");
    }
}

class Magic extends Hero {
    public Magic(String name, int health, int damage) {
        super(name, health, damage, "BOOST");
    }

    @Override
    public void applySuperPower(Boss boss, List<Hero> heroes) {
        int plusDamage = 1 + RPGGame.random.nextInt(5); // 1..5
        int count = 0;
        for (Hero hero : heroes) {
            if (hero.getHealth() > 0 && !(hero instanceof Witcher)) {
                hero.setDamage(hero.getDamage() + plusDamage);
                count++;
            }
        }
        System.out.println("Magic " + getName() + " uses BOOST: +" +
                plusDamage + " damage to " + count + " allies.");
    }
}

class Berserk extends Hero {
    private int blockedDamage = 0;

    public Berserk(String name, int health, int damage) {
        super(name, health, damage, "BLOCK_DAMAGE");
    }

    @Override
    public void applySuperPower(Boss boss, List<Hero> heroes) {
        boss.setHealth(boss.getHealth() - blockedDamage);
        System.out.println("Berserk " + getName() +
                " uses BLOCK_DAMAGE and returns " + blockedDamage + " damage to boss.");
    }

    public int getBlockedDamage() {
        return blockedDamage;
    }

    public void setBlockedDamage(int blockedDamage) {
        this.blockedDamage = blockedDamage;
    }
}

class Medic extends Hero {
    private int healPoints;

    public Medic(String name, int health, int damage, int healPoints) {
        super(name, health, damage, "HEAL");
        this.healPoints = healPoints;
    }

    @Override
    public void applySuperPower(Boss boss, List<Hero> heroes) {
        for (Hero hero : heroes) {
            if (hero.getHealth() > 0 && hero != this) {
                hero.setHealth(hero.getHealth() + healPoints);
                System.out.println("Medic " + getName() + " heals " +
                        hero.getName() + " for " + healPoints + " hp.");
            }
        }
    }
}

class Witcher extends Hero {
    public Witcher(String name, int health) {
        super(name, health, 0, "REVIVE");
    }

    @Override
    public void applySuperPower(Boss boss, List<Hero> heroes) {
        for (Hero hero : heroes) {
            if (hero.getHealth() == 0 && getHealth() > 0) {
                hero.setHealth(getHealth());
                setHealth(0);
                System.out.println("Witcher " + getName() +
                        " uses REVIVE and gives life to " + hero.getName() +
                        " (" + hero.getHealth() + " hp).");
                break;
            }
        }
    }
}

class Hacker extends Hero {
    public Hacker(String name, int health, int damage) {
        super(name, health, damage, "STEALING_HP");
    }

    @Override
    public void applySuperPower(Boss boss, List<Hero> heroes) {
        if (RPGGame.roundNumber % 2 == 1) {
            int hpAmount = 1 + RPGGame.random.nextInt(20); // 1..20
            Hero chosenHero = heroes.get(RPGGame.random.nextInt(heroes.size()));
            boss.setHealth(boss.getHealth() - hpAmount);
            chosenHero.setHealth(chosenHero.getHealth() + hpAmount);
            System.out.println("Hacker " + getName() + " uses STEALING_HP: stole " +
                    hpAmount + " hp from the BOSS and gave it to " + chosenHero.getName() + ".");
        }
    }
}

class Gambler extends Hero {
    public Gambler(String name, int health, int damage) {
        super(name, health, damage, "GAMBLING");
    }

    @Override
    public void applySuperPower(Boss boss, List<Hero> heroes) {
        boolean allHeroesDead = true;
        for (Hero hero : heroes) {
            if (hero.getHealth() > 0 && hero != this) {
                allHeroesDead = false;
                break;
            }
        }
        if (allHeroesDead) {
            return;
        }

        int dice1 = 1 + RPGGame.random.nextInt(6);
        int dice2 = 1 + RPGGame.random.nextInt(6);

        if (dice1 == dice2) {
            int dmg = dice1 * dice2;
            boss.setHealth(boss.getHealth() - dmg);
            System.out.println("Gambler " + getName() +
                    " uses GAMBLING and did " + dmg + " damage to the BOSS (dice " +
                    dice1 + " and " + dice2 + ").");
        } else {
            Hero chosenHero = heroes.get(RPGGame.random.nextInt(heroes.size()));
            while (chosenHero.getHealth() == 0 || chosenHero == this) {
                chosenHero = heroes.get(RPGGame.random.nextInt(heroes.size()));
            }
            int dmg = dice1 + dice2;
            chosenHero.setHealth(chosenHero.getHealth() - dmg);
            System.out.println("Gambler " + getName() +
                    " uses GAMBLING and did " + dmg + " damage to teammate " +
                    chosenHero.getName() + " (dice " + dice1 + " and " + dice2 + ").");
        }
    }
}

class Avenger extends Hero {
    public Avenger(String name, int health, int damage) {
        super(name, health, damage, "DEFENCE_TEAM");
    }

    @Override
    public void applySuperPower(Boss boss, List<Hero> heroes) {
        int ifDo = 1 + RPGGame.random.nextInt(100); // 1..100
        if (ifDo < 20) {
            RPGGame.bossCanAttack = false;
            System.out.println("Avenger " + getName() +
                    " uses DEFENCE_TEAM and blocks boss for the next round.");
        } else {
            System.out.println("Avenger " + getName() +
                    " tried DEFENCE_TEAM but it failed this time.");
        }
    }
}

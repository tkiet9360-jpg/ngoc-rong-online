package com.dang.dragonboy.du_lieu;

/**
 * Deterministic, device-local combat primitives for the offline single-player mode.
 *
 * This class deliberately has no LibGDX, HTTP, websocket, or server dependencies.
 * Rendering/input integration is kept in the screen/HUD layer.
 */
public final class LocalOfflineCombat {
    private LocalOfflineCombat() {}

    public static final class Monster {
        public final String id;
        public final String name;
        public final int mapId;
        public float x;
        public float y;
        public final float maxHp;
        public final float attackDamage;
        public final float attackRange;
        public final float moveSpeed;
        public final long experienceReward;
        private float hp;
        private float attackCooldown;
        private boolean defeated;

        public Monster(String id, String name, int mapId, float x, float y,
                       float maxHp, float attackDamage, float attackRange,
                       float moveSpeed, long experienceReward) {
            if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("Monster id is required");
            if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Monster name is required");
            if (mapId < 0 || maxHp <= 0f || attackDamage < 0f || attackRange < 0f
                    || moveSpeed < 0f || experienceReward < 0L) {
                throw new IllegalArgumentException("Invalid monster stats");
            }
            this.id = id;
            this.name = name;
            this.mapId = mapId;
            this.x = x;
            this.y = y;
            this.maxHp = maxHp;
            this.hp = maxHp;
            this.attackDamage = attackDamage;
            this.attackRange = attackRange;
            this.moveSpeed = moveSpeed;
            this.experienceReward = experienceReward;
        }

        public float getHp() { return hp; }
        public boolean isDefeated() { return defeated; }
        public float getHpRatio() { return hp / maxHp; }

        /** Restores a previously defeated local monster without granting rewards again. */
        public void restoreDefeated() {
            hp = 0f;
            defeated = true;
        }

        /** Returns true exactly once when this hit defeats the monster. */
        public boolean receiveDamage(float damage) {
            if (defeated || damage <= 0f || Float.isNaN(damage) || Float.isInfinite(damage)) return false;
            hp = Math.max(0f, hp - damage);
            if (hp == 0f) {
                defeated = true;
                return true;
            }
            return false;
        }

        /**
         * Simple deterministic pursuit for the offline prototype. Monsters only move when
         * the player is nearby, stop at their attack distance, and never teleport.
         */
        public void updateMovement(float playerX, float playerY, float deltaSeconds) {
            if (defeated || moveSpeed <= 0f || deltaSeconds <= 0f
                    || Float.isNaN(deltaSeconds) || Float.isInfinite(deltaSeconds)) return;
            float dx = playerX - x;
            float dy = playerY - y;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            float noticeRange = Math.max(180f, attackRange * 4f);
            float stopRange = Math.max(24f, attackRange * 0.85f);
            if (distance <= stopRange || distance > noticeRange || distance <= 0.001f) return;
            float step = Math.min(distance - stopRange, moveSpeed * Math.min(deltaSeconds, 0.1f));
            x += (dx / distance) * step;
            y += (dy / distance) * step;
        }

        /** Returns damage dealt; zero when out of range, defeated, or still cooling down. */
        public float tryAttack(float playerX, float playerY, float deltaSeconds) {
            if (defeated || attackDamage <= 0f) return 0f;
            attackCooldown = Math.max(0f, attackCooldown - Math.max(0f, deltaSeconds));
            float dx = playerX - x;
            float dy = playerY - y;
            if (dx * dx + dy * dy > attackRange * attackRange || attackCooldown > 0f) return 0f;
            attackCooldown = 1.25f;
            return attackDamage;
        }
    }

    /** Basic local damage calculation; callers provide already-resolved skill multiplier. */
    public static float calculatePlayerDamage(float baseDamage, float skillMultiplier) {
        if (baseDamage <= 0f || skillMultiplier <= 0f
                || Float.isNaN(baseDamage) || Float.isNaN(skillMultiplier)
                || Float.isInfinite(baseDamage) || Float.isInfinite(skillMultiplier)) return 0f;
        return Math.max(1f, baseDamage * skillMultiplier);
    }

    /** Stable starter-area spawn data; map IDs follow the existing client map convention. */
    public static Monster[] createStarterAreaMonsters() {
        return new Monster[] {
            new Monster("offline_aru_001", "Nấm lùn", 2, 1150f, 175f, 120f, 8f, 48f, 22f, 15L),
            new Monster("offline_aru_002", "Nấm lùn", 2, 1390f, 175f, 120f, 8f, 48f, 22f, 15L),
            new Monster("offline_aru_003", "Chó sói", 2, 1660f, 175f, 220f, 14f, 58f, 28f, 30L)
        };
    }
}

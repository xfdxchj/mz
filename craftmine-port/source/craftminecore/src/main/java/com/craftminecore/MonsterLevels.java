package com.craftminecore;

import net.minecraft.util.RandomSource;

/**
 * 怪物等级分布：N = 本局进入世界次数（最大等级），等级 l ∈ [1, N]。
 *
 * <p>峰值 p = round(0.75N)，低段 l ≤ floor(0.4N) 取 q。
 * <ul>
 *   <li>l ≤ p：权重 w = l</li>
 *   <li>l &gt; p：权重 w = p · (1 − 0.5·(l−p)/(N−p))（峰值 100% 线性降到末级 50%）</li>
 *   <li>低段整段 ×c，使低段总概率恰好 15%</li>
 *   <li>最后归一化</li>
 * </ul>
 */
public final class MonsterLevels {
    private MonsterLevels() {
    }

    public static int roll(RandomSource random, int maxLevel) {
        if (maxLevel <= 1) {
            return 1;
        }
        int peak = Math.max(1, (int) Math.round(maxLevel * 0.75D));
        int lowEnd = (int) Math.floor(maxLevel * 0.4D);
        double[] weights = new double[maxLevel + 1];
        double lowSum = 0.0D;
        double highSum = 0.0D;
        for (int level = 1; level <= maxLevel; level++) {
            double weight;
            if (level <= peak) {
                weight = level;
            } else if (peak >= maxLevel) {
                weight = peak;
            } else {
                weight = peak * (1.0D - 0.5D * (level - peak) / (maxLevel - peak));
            }
            weights[level] = weight;
            if (level <= lowEnd) {
                lowSum += weight;
            } else {
                highSum += weight;
            }
        }
        if (lowEnd > 0 && lowSum > 0.0D && highSum > 0.0D) {
            double scale = (0.15D / 0.85D) * (highSum / lowSum);
            for (int level = 1; level <= lowEnd; level++) {
                weights[level] *= scale;
            }
        }
        double total = 0.0D;
        for (int level = 1; level <= maxLevel; level++) {
            total += weights[level];
        }
        double roll = random.nextDouble() * total;
        double acc = 0.0D;
        for (int level = 1; level <= maxLevel; level++) {
            acc += weights[level];
            if (roll < acc) {
                return level;
            }
        }
        return maxLevel;
    }
}

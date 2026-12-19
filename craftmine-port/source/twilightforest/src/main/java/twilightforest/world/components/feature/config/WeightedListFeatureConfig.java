package twilightforest.world.components.feature.config;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.Optional;
import java.util.stream.Stream;

public class WeightedListFeatureConfig implements FeatureConfiguration {
	public static final Codec<WeightedListFeatureConfig> CODEC = WeightedList.codec(Weighted.codec(PlacedFeature.CODEC)).xmap(WeightedListFeatureConfig::new, c -> c.randomFeatures);

	private final WeightedList<Weighted<Holder<PlacedFeature>>> randomFeatures;

	public WeightedListFeatureConfig(SimpleWeightedRandomList<Holder<PlacedFeature>> randomFeatures) {
		this.randomFeatures = randomFeatures;
	}

	public Optional<Holder<PlacedFeature>> getRandomFeature(RandomSource random) {
		return this.randomFeatures.getRandom(random).map(Weighted::value);
	}

	@Override
	public Stream<ConfiguredFeature<?, ?>> getFeatures() {
		return this.randomFeatures.unwrap()
			.stream()
			.map(Weighted::value)
			.map(Holder::value)
			.map(PlacedFeature::feature)
			.map(Holder::value)
			.flatMap(ConfiguredFeature::getFeatures);
	}
}

package WayofTime.alchemicalWizardry.common.summoning.meteor;

import WayofTime.alchemicalWizardry.AlchemicalWizardry;
import WayofTime.alchemicalWizardry.api.alchemy.energy.Reagent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

import static WayofTime.alchemicalWizardry.common.summoning.meteor.MeteorComponent.defaultMeteorBlock;
import static WayofTime.alchemicalWizardry.common.summoning.meteor.MeteorReagentRegistry.getFillerList;

public class DenseMeteor extends Meteor {

    private int DENSE_RADIUS_SCALING;

    public DenseMeteor() {
        super();
    }

    public DenseMeteor(Meteor m) {
        this.focusItem = m.focusItem;
        this.radius = m.radius;
        this.cost = m.cost;
        this.fillerChance = m.fillerChance;
        this.filler = m.filler;
        this.ores = m.ores;
    }

    @Override
    public void createMeteorImpact(World world, int x, int y, int z, List<Reagent> reagents) {
        int radius = getNewRadius(this.radius, reagents);
        float fillerChance = getNewFillerChance(this.fillerChance, reagents);

        if (MeteorReagentRegistry.doExplosions(reagents)) {
            world.createExplosion(null, x, y, z, radius * 4, MeteorReagentRegistry.doMeteorsDestroyBlocks(reagents));
        }

        List<MeteorComponent> oreList = removeBlocksMissingRequiredReagents(this.ores, reagents);
        List<MeteorComponent> fillerList = getNewFillerList(this.filler, reagents);

        int totalComponentWeight = MeteorComponent.getTotalListWeight(oreList);
        int totalFillerWeight = MeteorComponent.getTotalListWeight(fillerList);

        for (int i = -radius; i <= radius; i++) {
            for (int j = -radius; j <= radius; j++) {
                for (int k = -radius; k <= radius; k++) {
                    if (i * i + j * j + k * k >= (radius + 0.50f) * (radius + 0.50f)) {
                        continue;
                    }

                    if (!world.isAirBlock(x + i, y + j, z + k)) {
                        continue;
                    }

                    if (fillerChance < 100 && (fillerChance <= 0 || world.rand.nextFloat() * 100 >= fillerChance)) {
                        this.setOre(x, y, z, world);
                    } else {
                        this.setFiller(x, y, z, world);
                    }
                }
            }
        }
    }

    public static int getNewRadius(int radius, List<Reagent> reagents) {
        radius += MeteorReagentRegistry.getLargestRadiusIncrease(reagents) / 2;
        radius += MeteorReagentRegistry.getLargestRadiusDecrease(reagents) / 2;
        return radius;
    }

    public static float getNewFillerChance(float fillerChance, List<Reagent> reagents) {
        // Don't add filler to meteors that have none
        if (fillerChance <= 0) {
            return 0;
        }

        float increase = MeteorReagentRegistry.getLargestFillerChanceIncrease(reagents);
        float decrease = MeteorReagentRegistry.getLargestFillerChanceDecrease(reagents);
        // Avoid division by zero
        if (decrease == -100) {
            return 0;
        }

        fillerChance += MeteorReagentRegistry.getLargestRawFillerChanceIncrease(reagents);
        fillerChance += MeteorReagentRegistry.getLargestRawFillerChanceDecrease(reagents);
        if (increase > 0) {
            fillerChance = 100 * (fillerChance + increase) / (100 + increase);
        } else if (decrease < 0) {
            fillerChance = 100 * (fillerChance + decrease) / (100 + decrease);
        }
        return Math.max(0, Math.min(fillerChance, 100));
    }

    /**
     * Sets a randomly chosen block from blocklist according to the MeteorComponent weights at position x, y, z in the
     * provided world.
     */
    private void setMeteorBlock(int x, int y, int z, World world, List<MeteorComponent> blockList,
                                int totalListWeight) {
        int randNum = world.rand.nextInt(totalListWeight);
        for (MeteorComponent component : blockList) {
            randNum -= component.getWeight();

            if (randNum < 0) {
                ItemStack blockStack = component.getBlock();
                if (blockStack != null && blockStack.getItem() instanceof ItemBlock) {
                    ((ItemBlock) blockStack.getItem())
                        .placeBlockAt(blockStack, null, world, x, y, z, 0, 0, 0, 0, blockStack.getItemDamage());
                    // if (AlchemicalWizardry.isGregTechLoaded) setGTOresNaturalIfNeeded(world, x, y, z);
                    world.markBlockForUpdate(x, y, z);
                    break;
                }
            }
        }
    }

    private void setOre(int x, int y, int z, World world) {
        ItemStack blockStack = new ItemStack(Blocks.cobblestone);
        if (blockStack != null && blockStack.getItem() instanceof ItemBlock) {
            ((ItemBlock) blockStack.getItem()).placeBlockAt(blockStack, null, world, x, y, z, 0, 0, 0, 0, blockStack.getItemDamage());
            world.markBlockForUpdate(x, y, z);
        }
    }

    private void setFiller(int x, int y, int z, World world) {
        ItemStack blockStack = new ItemStack(Blocks.stone);
        if (blockStack != null && blockStack.getItem() instanceof ItemBlock) {
            ((ItemBlock) blockStack.getItem()).placeBlockAt(blockStack, null, world, x, y, z, 0, 0, 0, 0, blockStack.getItemDamage());
            world.markBlockForUpdate(x, y, z);
        }
    }
}

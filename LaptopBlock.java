git add . && git commit -m "Add DevCraft mod" && git pushpackage com.devcraft.mod.block;

import com.devcraft.mod.block.entity.LaptopBlockEntity;
import com.devcraft.mod.block.entity.ModBlockEntities;
import com.devcraft.mod.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LaptopBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 10.0D, 15.0D);

    public LaptopBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof LaptopBlockEntity laptop)) return InteractionResult.PASS;

        if (laptop.isCompiling()) {
            player.displayClientMessage(
                    Component.literal("Компиляция: " + laptop.getProgressPercent() + "%...")
                            .withStyle(ChatFormatting.YELLOW),
                    true);
            return InteractionResult.CONSUME;
        }

        ItemStack held = player.getItemInHand(hand);
        if (!held.is(ModItems.FLASH_DRIVE_EMPTY.get())) {
            player.displayClientMessage(
                    Component.literal("Возьми пустую флешку (+1 редстоун в инвентаре)")
                            .withStyle(ChatFormatting.GRAY),
                    true);
            return InteractionResult.CONSUME;
        }

        if (!player.getAbilities().instabuild) {
            int redstoneSlot = findRedstoneSlot(player);
            if (redstoneSlot == -1) {
                player.displayClientMessage(
                        Component.literal("Нужен 1 редстоун для запуска компиляции!")
                                .withStyle(ChatFormatting.RED),
                        true);
                return InteractionResult.CONSUME;
            }
            player.getInventory().getItem(redstoneSlot).shrink(1);
            held.shrink(1);
        }

        boolean hasDuck = player.getOffhandItem().is(ModItems.RUBBER_DUCK.get());
        laptop.startCompiling(hasDuck);
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_PLING.get(), SoundSource.BLOCKS, 0.7F, 1.4F);

        player.displayClientMessage(
                Component.literal(hasDuck
                                ? "Компиляция запущена (Уточка активна: шанс бага снижен!)"
                                : "Компиляция запущена...")
                        .withStyle(hasDuck ? ChatFormatting.GREEN : ChatFormatting.AQUA),
                true);

        return InteractionResult.CONSUME;
    }

    private int findRedstoneSlot(Player player) {
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack s = player.getInventory().items.get(i);
            if (s.is(Items.REDSTONE)) return i;
        }
        return -1;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof LaptopBlockEntity laptop && laptop.isCompiling()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                        new ItemStack(ModItems.FLASH_DRIVE_EMPTY.get()));
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LaptopBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.LAPTOP_BE.get(),
                LaptopBlockEntity::tick);
    }
}

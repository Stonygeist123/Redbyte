package net.stonygeist.redbyte.interpreter.data_types;

import com.google.common.collect.ImmutableList;
import net.minecraft.network.chat.Component;
import net.stonygeist.redbyte.interpreter.Evaluator;
import net.stonygeist.redbyte.interpreter.data_types.primitives.BooleanType;
import net.stonygeist.redbyte.interpreter.data_types.primitives.NumberType;
import net.stonygeist.redbyte.interpreter.symbols.MethodSymbol;
import net.stonygeist.redbyte.interpreter.symbols.PropertySymbol;
import net.stonygeist.redbyte.interpreter.symbols.TypeSymbol;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class ListType extends DataType {
    private final List<DataType> value;
    public static final TypeSymbol TYPE = TypeSymbol.listOf(DataType.TYPE);

    public ListType(List<DataType> value, TypeSymbol elementType) {
        super(TypeSymbol.listOf(elementType));
        this.value = new ArrayList<>(value);
    }

    public List<DataType> getValue() {
        return value;
    }

    public static void declareMembers(@NotNull TypeSymbol listType) {
        if (listType.getElementType() == null)
            throw new NullPointerException();

        listType.declareMembers(self -> {
            self.addProperty(new PropertySymbol("size", NumberType.TYPE, Component.translatable("docs.redbyte.description.properties.list.size")), x -> new NumberType(((ListType) x).getValue().size()));
            self.addMethods(
                    new MethodSymbol("add", ImmutableList.of(self.getElementType()), NothingDataType.TYPE, (ev, robo, object, args) -> {
                        ((ListType) object).getValue().add(args[0]);
                        return new NothingDataType();
                    }, Component.translatable("docs.redbyte.description.functions.list.add")),
                    new MethodSymbol("remove", ImmutableList.of(NumberType.TYPE),
                            self.getElementType(), (ev, robo, object, args) -> {
                        float index = ((NumberType) args[0]).getValue();
                        if (Math.floor(index) != index)
                            throw new Evaluator.CallEvaluationError(Component.translatable("runtime.redbyte.error.index_must_be_int"), 0);
                        if (index < 0 || index >= ((ListType) object).getValue().size())
                            throw new Evaluator.CallEvaluationError(Component.translatable("runtime.redbyte.error.index_out_of_bounds"), 0);
                        return ((ListType) object).getValue().remove((int) index);
                    }, Component.translatable("docs.redbyte.description.functions.list.remove")),
                    new MethodSymbol("sub", ImmutableList.of(NumberType.TYPE, NumberType.TYPE), self, (ev, robo, object, args) -> {
                        float from = ((NumberType) args[0]).getValue();
                        float to = ((NumberType) args[1]).getValue();
                        if (Math.floor(from) != from)
                            throw new Evaluator.CallEvaluationError(Component.translatable("runtime.redbyte.error.index_must_be_int"), 0);
                        if (from < 0 || from > ((ListType) object).getValue().size())
                            throw new Evaluator.CallEvaluationError(Component.translatable("runtime.redbyte.error.index_out_of_bounds"), 0);

                        if (Math.floor(to) != to)
                            throw new Evaluator.CallEvaluationError(Component.translatable("runtime.redbyte.error.index_must_be_int"), 1);
                        if (to < 0 || to > ((ListType) object).getValue().size())
                            throw new Evaluator.CallEvaluationError(Component.translatable("runtime.redbyte.error.index_out_of_bounds"), 1);

                        if (to < from)
                            throw new Evaluator.CallEvaluationError(Component.translatable("runtime.redbyte.error.arg_must_greater_than", 2, 1), 2);

                        return new ListType(((ListType) object).getValue().subList((int) from, (int) to), self.getElementType());
                    }, Component.translatable("docs.redbyte.description.functions.list.sub")),
                    new MethodSymbol("is_empty", ImmutableList.of(),
                            BooleanType.TYPE, (ev, robo, object, args)
                            -> new BooleanType(((ListType) object).getValue().isEmpty()),
                            Component.translatable("docs.redbyte.description.functions.list.is_empty")),
                    new MethodSymbol("has", ImmutableList.of(self.getElementType()),
                            BooleanType.TYPE, (ev, robo, object, args)
                            -> new BooleanType(((ListType) object).getValue().contains(args[0])),
                            Component.translatable("docs.redbyte.description.functions.list.has")),
                    new MethodSymbol("index_of", ImmutableList.of(self.getElementType()),
                            NumberType.TYPE, (ev, robo, object, args)
                            -> new NumberType(((ListType) object).getValue().indexOf(args[0])),
                            Component.translatable("docs.redbyte.description.functions.list.index_of")),
                    new MethodSymbol("last", ImmutableList.of(),
                            self.getBase(), (ev, robo, object, args)
                            -> ((ListType) object).getValue().getLast(),
                            Component.translatable("docs.redbyte.description.functions.list.last")),
                    new MethodSymbol("clear", ImmutableList.of(),
                            NothingDataType.TYPE, (ev, robo, object, args) -> {
                        ((ListType) object).getValue().clear();
                        return new NothingDataType();
                    }, Component.translatable("docs.redbyte.description.functions.list.clear"))
            );
        });
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof ListType o && o.getValue().size() == getValue().size() && o.getValue().equals(getValue());
    }
}

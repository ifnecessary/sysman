package sysman.LocalTypes;
@Deprecated
@FunctionalInterface
public interface TetraFunction<A,B,C,D,R> {
    R apply(A a,B b,C c,D d);
}

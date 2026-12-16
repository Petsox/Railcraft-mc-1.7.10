package mods.railcraft.common.carts;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fox-Traincraft rolling stock seats several riders: the first rides the cart itself, every further one a seat entity
 * of its own. Such a cart still takes passengers while it has a free seat, although someone already rides it.
 *
 * <p>The cart is recognised by Fox-Traincraft's public seat methods, so Railcraft needs no Traincraft classes. The
 * class uses nothing from Minecraft either, which lets it be added to a built Railcraft jar as it is.</p>
 */
public final class FoxTCSeats {

    private static final Map<Class<?>, Method[]> seatMethods = new ConcurrentHashMap<Class<?>, Method[]>();
    private static final Method[] NO_SEAT_METHODS = new Method[0];

    private FoxTCSeats() {
    }

    /**
     * @param cart a minecart
     * @return whether the cart is Fox-Traincraft rolling stock with at least one free seat
     */
    public static boolean hasFreeSeat(Object cart) {
        if (cart == null)
            return false;
        Method[] methods = getSeatMethods(cart.getClass());
        if (methods.length == 0)
            return false;
        try {
            int seats = (Integer) methods[0].invoke(cart);
            for (int seat = 0; seat < seats; seat++) {
                if ((Boolean) methods[1].invoke(cart, seat))
                    return true;
            }
        } catch (Exception ex) {
            return false;
        }
        return false;
    }

    /** Returns a cart class's seat count and seat availability methods, or an empty array when it has none. */
    private static Method[] getSeatMethods(Class<?> cartClass) {
        Method[] methods = seatMethods.get(cartClass);
        if (methods == null) {
            try {
                methods = new Method[]{cartClass.getMethod("getSeatCount"), cartClass.getMethod("isSeatAvailable", int.class)};
                if (methods[0].getReturnType() != int.class || methods[1].getReturnType() != boolean.class)
                    methods = NO_SEAT_METHODS;
            } catch (NoSuchMethodException ex) {
                methods = NO_SEAT_METHODS;
            }
            seatMethods.put(cartClass, methods);
        }
        return methods;
    }
}

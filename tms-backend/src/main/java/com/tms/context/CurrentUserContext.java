package com.tms.context;

public class CurrentUserContext {
    private static final ThreadLocal<CurrentUser> currentUserHolder = new ThreadLocal<>();
    
    public static void set(CurrentUser user) {
        currentUserHolder.set(user);
    }
    
    public static CurrentUser get() {
        return currentUserHolder.get();
    }
    
    public static void clear() {
        currentUserHolder.remove();
    }
}

package be.ucll.cloudnative.groep9.transactions.model;

public enum Category {
    // Expense Categories
    GROCERIES,
    RENT,
    UTILITIES,
    TRANSPORT,
    HEALTH,
    INSURANCE,
    ENTERTAINMENT,
    EATING_OUT,
    SHOPPING,
    SUBSCRIPTIONS,
    TRAVEL,
    TAX,
    DEBT_PAYMENT,

    // Income Categories
    SALARY,
    BONUS,
    GIFT,
    INTEREST,
    SAVINGS,

    // Fallback Categories
    UNCATEGORIZED,
    OTHER;
}
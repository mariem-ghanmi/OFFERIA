package com.offeria.service;

import java.util.List;

/** Types de notifications internes. */
public final class NotificationType {
    private NotificationType() {}
    public static final String OFFER_NEW = "OFFER_NEW";
    public static final String OFFER_DECISION = "OFFER_DECISION";
    public static final String REQUEST_NEW = "REQUEST_NEW";
    public static final String MESSAGE_NEW = "MESSAGE_NEW";
    public static final String RESERVATION_NEW = "RESERVATION_NEW";
    public static final String RESERVATION_CONFIRMED = "RESERVATION_CONFIRMED";
    public static final String RESERVATION_CANCELLED = "RESERVATION_CANCELLED";
    public static final String RESERVATION_REMINDER = "RESERVATION_REMINDER";
    public static final String REVIEW_RECEIVED = "REVIEW_RECEIVED";
    public static final String FAVORITE_ADDED = "FAVORITE_ADDED";
    public static final String VERIFICATION_DECISION = "VERIFICATION_DECISION";
    public static final String STOCK_LOW = "STOCK_LOW";
    public static final String NEW_LOGIN = "NEW_LOGIN";
    public static final String UNUSUAL_LOGIN = "UNUSUAL_LOGIN";
    public static final String SECURITY_CHANGE = "SECURITY_CHANGE";
    public static final String QUOTE = "QUOTE";
    public static final String EXCHANGE = "EXCHANGE";
    public static final String DONATION = "DONATION";
    public static final String LOYALTY = "LOYALTY";
    public static final String MODERATION = "MODERATION";
    public static final String ADMIN_ALERT = "ADMIN_ALERT";

    public static final List<String> ALL = List.of(OFFER_NEW, OFFER_DECISION, REQUEST_NEW, MESSAGE_NEW, RESERVATION_NEW,
            RESERVATION_CONFIRMED, RESERVATION_CANCELLED, RESERVATION_REMINDER, REVIEW_RECEIVED, FAVORITE_ADDED,
            VERIFICATION_DECISION, STOCK_LOW, NEW_LOGIN, UNUSUAL_LOGIN, SECURITY_CHANGE, QUOTE, EXCHANGE, DONATION, LOYALTY, MODERATION);
}

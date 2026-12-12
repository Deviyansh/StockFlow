package com.stockflow.domain;
public final class InventoryRules {
 private InventoryRules(){}
 public static int available(int onHand,int reserved){if(onHand<0||reserved<0||reserved>onHand)throw new IllegalArgumentException("Invalid inventory quantities");return onHand-reserved;}
 public static boolean canReserve(int onHand,int reserved,int requested){return requested>0&&onHand>=reserved&&reserved>=0&&onHand-reserved>=requested;}
}

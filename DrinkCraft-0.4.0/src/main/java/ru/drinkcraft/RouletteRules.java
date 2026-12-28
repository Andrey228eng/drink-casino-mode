package ru.drinkcraft;

/** European single-zero roulette using only in-game inventory items. */
public final class RouletteRules {
    public static final int STRAIGHT=0, V_SPLIT=1,H_SPLIT=2,STREET=3,CORNER=4,SIX=5,ZERO_SPLIT=6,ZERO_TRIO=7,FIRST_FOUR=8,
        RED=9,BLACK=10,EVEN=11,ODD=12,LOW=13,HIGH=14,DOZEN_1=15,DOZEN_2=16,DOZEN_3=17,COLUMN_1=18,COLUMN_2=19,COLUMN_3=20;
    public static final String[] NAMES={"Одно число","Пара в тройке","Пара по горизонтали","Тройка","Угол","Две тройки","Ноль + число","Трио с нулём","Первые четыре","Красное","Чёрное","Чёт","Нечёт","1–18","19–36","1–12","13–24","25–36","Ряд 1","Ряд 2","Ряд 3"};
    private static final int[] REDS={1,3,5,7,9,12,14,16,18,19,21,23,25,27,30,32,34,36};
    public static boolean red(int n){for(int r:REDS)if(r==n)return true;return false;}
    public static boolean valid(int type,int anchor){if(type<0||type>20||anchor<0||anchor>36)return false;switch(type){case STRAIGHT:return true;case V_SPLIT:return anchor>=1&&anchor%3!=0;case H_SPLIT:return anchor>=1&&anchor<=33;case STREET:return anchor>=1;case CORNER:return anchor>=1&&anchor<=33&&anchor%3!=0;case SIX:return anchor>=1&&anchor<=33;case ZERO_SPLIT:return anchor>=1&&anchor<=3;case ZERO_TRIO:return anchor==1||anchor==2;case FIRST_FOUR:return anchor==0;default:return true;}}
    public static boolean covers(int type,int anchor,int n){if(n<0||n>36||!valid(type,anchor))return false;int base=anchor==0?0:((anchor-1)/3)*3+1;switch(type){case STRAIGHT:return n==anchor;case V_SPLIT:return n==anchor||n==anchor+1;case H_SPLIT:return n==anchor||n==anchor+3;case STREET:return n>=base&&n<=base+2;case CORNER:return n==anchor||n==anchor+1||n==anchor+3||n==anchor+4;case SIX:return n>=base&&n<=base+5;case ZERO_SPLIT:return n==0||n==anchor;case ZERO_TRIO:return n==0||n==anchor||n==anchor+1;case FIRST_FOUR:return n<=3;case RED:return n>0&&red(n);case BLACK:return n>0&&!red(n);case EVEN:return n>0&&n%2==0;case ODD:return n%2==1;case LOW:return n>0&&n<=18;case HIGH:return n>=19;case DOZEN_1:case DOZEN_2:case DOZEN_3:return n>=(type-DOZEN_1)*12+1&&n<=(type-DOZEN_1+1)*12;case COLUMN_1:case COLUMN_2:case COLUMN_3:return n>0&&(n-1)%3==type-COLUMN_1;default:return false;}}
    public static int multiplier(int type){switch(type){case STRAIGHT:return 36;case V_SPLIT:case H_SPLIT:case ZERO_SPLIT:return 18;case STREET:case ZERO_TRIO:return 12;case CORNER:case FIRST_FOUR:return 9;case SIX:return 6;case DOZEN_1:case DOZEN_2:case DOZEN_3:case COLUMN_1:case COLUMN_2:case COLUMN_3:return 3;default:return 2;}}
    public static int firstAnchor(int type){for(int n=0;n<=36;n++)if(valid(type,n))return n;return 0;}
}

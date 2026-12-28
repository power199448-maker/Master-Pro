package com.masterpro.app;
public class MagicRollback4394Test {
    public static void main(String[] args) {
        assert MagicRollback4394.isRollback("4.39.1","4.39.2");
        assert MagicRollback4394.isRollback("4.39.9","4.39.10");
        assert MagicRollback4394.isRollback("4.9.10","4.10.0");
        assert MagicRollback4394.isRollback("3.99.99","4.0");
        assert !MagicRollback4394.isRollback("4.39.2","4.39.1");
        assert !MagicRollback4394.isRollback("4.39.1","4.39.1");
        assert !MagicRollback4394.isRollback("4.39","4.39.0");
        assert !MagicRollback4394.isRollback("test","4.39.1");
        assert !MagicRollback4394.isRollback(null,"4.39.1");
        assert !MagicRollback4394.isRollback("9999999999","4.39.1");
        assert MagicRollback4394.blocked(251,252).contains("252");
        assert MagicRollback4394.blocked(251,252).contains("Приложение не удаляйте");
        System.out.println("Magic Safe Rollback: 12 checks passed");
    }
}

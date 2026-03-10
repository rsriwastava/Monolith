package com.quantlab.core.model;

public enum UserType {
        CUG("CUG"),
        NON_CUG("NONCUG");

        private final String value;

        UserType(String value) {
                this.value = value;
        }

        public String getValue() {
                return value;
        }

        @Override
        public String toString() {
                return value;
        }
}


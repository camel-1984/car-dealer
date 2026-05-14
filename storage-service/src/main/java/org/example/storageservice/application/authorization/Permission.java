package org.example.storageservice.application.authorization;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
public enum Permission {
    VIEW_CAR, 
    VIEW_CAR_LIST, 
    VIEW_CAR_LIST_WITH_FILTER, 
    VIEW_ORDER_STOCK, 
    VIEW_ORDER_CUSTOM, 
    VIEW_ORDER_TEST_DRIVE,

    VIEW_CAR_PART,
    VIEW_CAR_PART_LIST,
    VIEW_CAR_MODEL,
    VIEW_CAR_MODEL_LIST,
    VIEW_ASSEMBLY_ORDER,
    VIEW_ASSEMBLY_ORDER_LIST,

    UPDATE_ORDER_STOCK_STATUS,
    UPDATE_ORDER_CUSTOM_STATUS,
    CANCEL_ORDER_STOCK,
    CANCEL_ORDER_CUSTOM,

    CREATE_ORDER_STOCK,
    CREATE_ORDER_CUSTOM, 
    CREATE_ORDER_TEST_DRIVE, 

    MAKE_AVAILABLE_FOR_TEST_DRIVE,
    MAKE_UN_AVAILABLE_FOR_TEST_DRIVE,
    REMOVE_TEST_DRIVE_ORDER,

    ADD_CAR, 
    ADD_CAR_PART,
    ADD_CAR_MODEL,
    CREATE_ASSEMBLY_ORDER,

    EDIT_CAR, 
    EDIT_CAR_PART,
    EDIT_CAR_MODEL,
    UPDATE_ASSEMBLY_ORDER,

    SOFT_DELETE_CAR,
    HARD_DELETE_CAR,
    DELETE_ASSEMBLY_ORDER,

    ADMIN_CRUD_ANY 
}

package org.example.storageservice.adapters.in.web.exception;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
public record ErrorResponse(int status, String message)
{}

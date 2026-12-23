package com.sap.bfx.cockpit.api;

import com.sap.bfx.api.AbstractFrontendController;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Controller;

@Controller
public class FrontendController extends AbstractFrontendController {

    public FrontendController(ApplicationContext applicationContext) {
        super(applicationContext);
    }
}
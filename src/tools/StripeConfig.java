/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package tools;

import com.stripe.Stripe;

/**
 *
 * @author ALPHA
 */
public class StripeConfig {

    public static final String STRIPE_SECRET_KEY = Secrets.get("STRIPE_SECRET_KEY");
    public static final String STRIPE_PUBLIC_KEY = Secrets.get("STRIPE_PUBLIC_KEY");

    static {
        Stripe.apiKey = STRIPE_SECRET_KEY;
    }
}

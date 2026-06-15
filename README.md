## :warning: Please read these instructions carefully and entirely first
* Clone this repository to your local machine.
* Use your IDE of choice to complete the assignment.
* When you have completed the assignment, you need to  push your code to this repository and [mark the assignment as completed by clicking here](https://app.snapcode.review/submission_links/10c0ceec-862a-4eb2-9c69-c00850f40736).
* Once you mark it as completed, your access to this repository will be revoked. Please make sure that you have completed the assignment and pushed all code from your local machine to this repository before you click the link.
* There is no time limit for this task - however, for guidance, it is expected to typically take around 1-2 hours.

# Begin the task

Write some code that provides the following basic shopping cart capabilities:

1. Add a product to the cart
   1. Specifying the product name and quantity
   2. Retrieve the product price by issuing a request to the [Price API](#price-api) specified below
   3. Cart state (totals, etc.) must be available

2. Calculate the state:
   1. Cart subtotal (sum of price for all items)
   2. Tax payable (charged at 12.5% on the subtotal)
   3. Total payable (subtotal + tax)
   4. Totals should be rounded up where required (to two decimal places)

## Price API

The price API is an existing API that returns the price details for a product, identified by it's name. The shopping cart should integrate with the price API to retrieve product prices. 

### Price API Service Details

Base URL: `https://equalexperts.github.io/`

View Product: `GET /backend-take-home-test-data/{product}.json`

List of available products
* `cheerios`
* `cornflakes`
* `frosties`
* `shreddies`
* `weetabix`

## Example
The below is a sample with the correct values you can use to confirm your calculations

### Inputs
* Add 1 × cornflakes @ 2.52 each
* Add another 1 x cornflakes @2.52 each
* Add 1 × weetabix @ 9.98 each
  
### Results  
* Cart contains 2 x cornflakes
* Cart contains 1 x weetabix
* Subtotal = 15.02
* Tax = 1.88
* Total = 16.90

# Shopping Cart – Equal Experts Take Home Assignment

## Overview

This project implements a simple in-memory shopping cart in Java. It supports adding products, fetching prices from an external API, and returning the current cart state with calculated totals.

The design focuses on simplicity, readability, and testability.

---

## Features

- Add products with name and quantity  
- Fetch product price from external Price API  
- Maintain cart state with items and totals  
- Calculate:
  - Subtotal  
  - Tax (12.5%)  
  - Total  
- All monetary values rounded to 2 decimal places  

---

## Cart State

The cart exposes its state using `CartState`, which contains:

- List of cart items (product + quantity)
- Calculated totals:
  - Subtotal
  - Tax
  - Total

This ensures a single consistent snapshot of the cart.

---

## Price API
https://equalexperts.github.io/backend-take-home-test-data/{product}.json

### Available products:

- cheerios  
- cornflakes  
- frosties  
- shreddies  
- weetabix  

---

## Assumptions

- Product names are unique identifiers  
- API always returns valid data for known products  
- Cart is in-memory only  
- Tax rate is fixed at 12.5%  
- Quantities accumulate for existing products  

---

## Trade-offs

- No caching of API responses (kept simple)  
- No persistence layer included  
- Totals are recalculated on each state request  
- Defensive copy used to protect internal state  

---

## Testing

Tests cover:

- Adding and accumulating products  
- Total calculations  
- Empty cart  
- Error scenarios (invalid quantity, API failure)  
- Edge cases (large values, rounding)  

---

## AI Usage

AI tools were used for:

- Edge Test case ideas  
- naming suggestions  
- Documentation support  

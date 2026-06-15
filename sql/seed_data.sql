USE JsDb;
GO

INSERT INTO dbo.app_user (username, full_name, email, password_hash, active_status)
VALUES
    ('admin', 'System Administrator', 'admin@ouchi.local', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 1);
GO

INSERT INTO dbo.product (product_name, category, description, unit_price, eco_rating, active_status)
VALUES
    ('Eco Bag Small', 'Reusable Bags', 'Small reusable shopping bag made from recycled fabric.', 4.50, 4.7, 1),
    ('Eco Box Medium', 'Packaging Boxes', 'Medium corrugated packaging box for retail shipping.', 2.80, 4.2, 1),
    ('Compost Wrap Roll', 'Eco Wraps', 'Compostable protective wrap for fragile items.', 6.40, 4.9, 1),
    ('Retail Carry Case', 'Display Packaging', 'Premium retail carry case for boutique outlets.', 8.75, 3.8, 1);
GO

INSERT INTO dbo.client (client_name, contact_person, phone, email, address_line1, address_line2, city, state, postal_code, active_status)
VALUES
    ('GreenMart Retail', 'Anita Perera', '+94 77 111 2233', 'orders@greenmart.example', '12 Lake Road', 'Retail Park', 'Colombo', 'Western', '00300', 1),
    ('FreshCart Stores', 'Nimal Fernando', '+94 71 555 8899', 'supply@freshcart.example', '88 Market Street', NULL, 'Kandy', 'Central', '20000', 1),
    ('Urban Basket', 'Shehan Silva', '+94 76 987 1234', 'procurement@urbanbasket.example', '145 Main Avenue', 'Unit 5', 'Galle', 'Southern', '80000', 1);
GO

INSERT INTO dbo.delivery_agent (full_name, phone, email, vehicle_type, vehicle_number, license_number, active_status)
VALUES
    ('Ruwan Jayasekara', '+94 70 222 3344', 'ruwan.agent@example.com', 'Van', 'CAB-7421', 'B4567821', 1),
    ('Piumi Nirosha', '+94 75 333 7788', 'piumi.agent@example.com', 'Motorbike', 'BGT-1903', 'C6621943', 1),
    ('Kasun Mendis', '+94 72 909 2121', 'kasun.agent@example.com', 'Lorry', 'NC-4432', 'D8812004', 1);
GO

INSERT INTO dbo.inventory (product_id, quantity_on_hand, reorder_level, last_stock_update)
SELECT product_id,
       CASE product_name
           WHEN 'Eco Bag Small' THEN 120
           WHEN 'Eco Box Medium' THEN 35
           WHEN 'Compost Wrap Roll' THEN 18
           WHEN 'Retail Carry Case' THEN 60
       END,
       CASE product_name
           WHEN 'Eco Bag Small' THEN 40
           WHEN 'Eco Box Medium' THEN 25
           WHEN 'Compost Wrap Roll' THEN 20
           WHEN 'Retail Carry Case' THEN 15
       END,
       SYSUTCDATETIME()
FROM dbo.product;
GO

INSERT INTO dbo.stock_in_history (product_id, supplier_name, quantity_added, stockin_date, remarks)
SELECT product_id, 'EcoPack Suppliers', 50, DATEADD(DAY, -20, CAST(GETDATE() AS DATE)), 'Monthly replenishment'
FROM dbo.product
WHERE product_name = 'Eco Bag Small';

INSERT INTO dbo.stock_in_history (product_id, supplier_name, quantity_added, stockin_date, remarks)
SELECT product_id, 'FlexWrap Manufacturing', 20, DATEADD(DAY, -10, CAST(GETDATE() AS DATE)), 'Urgent top-up'
FROM dbo.product
WHERE product_name = 'Compost Wrap Roll';
GO

DECLARE @client1 INT = (SELECT client_id FROM dbo.client WHERE client_name = 'GreenMart Retail');
DECLARE @client2 INT = (SELECT client_id FROM dbo.client WHERE client_name = 'FreshCart Stores');
DECLARE @product1 INT = (SELECT product_id FROM dbo.product WHERE product_name = 'Eco Bag Small');
DECLARE @product2 INT = (SELECT product_id FROM dbo.product WHERE product_name = 'Eco Box Medium');
DECLARE @product3 INT = (SELECT product_id FROM dbo.product WHERE product_name = 'Compost Wrap Roll');
DECLARE @agent1 INT = (SELECT agent_id FROM dbo.delivery_agent WHERE full_name = 'Ruwan Jayasekara');

INSERT INTO dbo.customer_order (client_id, order_date, status, subtotal, tax, total_amount, notes)
VALUES (@client1, DATEADD(DAY, -5, CAST(GETDATE() AS DATE)), 'Dispatched', 101.60, 10.16, 111.76, 'Deliver before noon');

DECLARE @order1 INT = SCOPE_IDENTITY();

INSERT INTO dbo.order_item (order_id, product_id, quantity, unit_price, line_total)
VALUES
    (@order1, @product1, 12, 4.50, 54.00),
    (@order1, @product2, 17, 2.80, 47.60);

INSERT INTO dbo.customer_order (client_id, order_date, status, subtotal, tax, total_amount, notes)
VALUES (@client2, DATEADD(DAY, -2, CAST(GETDATE() AS DATE)), 'Packed', 64.00, 6.40, 70.40, 'Handle fragile stock');

DECLARE @order2 INT = SCOPE_IDENTITY();

INSERT INTO dbo.order_item (order_id, product_id, quantity, unit_price, line_total)
VALUES
    (@order2, @product3, 10, 6.40, 64.00);

INSERT INTO dbo.delivery_assignment (order_id, agent_id, assigned_date, scheduled_delivery_date, delivery_status, remarks)
VALUES (@order1, @agent1, DATEADD(DAY, -4, CAST(GETDATE() AS DATE)), DATEADD(DAY, -3, CAST(GETDATE() AS DATE)), 'Out for Delivery', 'Customer requested a phone call before arrival');
GO

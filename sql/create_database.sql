USE master;
GO

IF DB_ID('JsDb') IS NULL
BEGIN
    CREATE DATABASE JsDb;
END
GO

USE JsDb;
GO

IF OBJECT_ID('dbo.delivery_assignment', 'U') IS NOT NULL DROP TABLE dbo.delivery_assignment;
IF OBJECT_ID('dbo.order_item', 'U') IS NOT NULL DROP TABLE dbo.order_item;
IF OBJECT_ID('dbo.customer_order', 'U') IS NOT NULL DROP TABLE dbo.customer_order;
IF OBJECT_ID('dbo.stock_in_history', 'U') IS NOT NULL DROP TABLE dbo.stock_in_history;
IF OBJECT_ID('dbo.inventory', 'U') IS NOT NULL DROP TABLE dbo.inventory;
IF OBJECT_ID('dbo.delivery_agent', 'U') IS NOT NULL DROP TABLE dbo.delivery_agent;
IF OBJECT_ID('dbo.client', 'U') IS NOT NULL DROP TABLE dbo.client;
IF OBJECT_ID('dbo.product', 'U') IS NOT NULL DROP TABLE dbo.product;
IF OBJECT_ID('dbo.app_user', 'U') IS NOT NULL DROP TABLE dbo.app_user;
GO

CREATE TABLE dbo.app_user (
    user_id INT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(50) NOT NULL UNIQUE,
    full_name NVARCHAR(120) NOT NULL,
    email NVARCHAR(120) NULL UNIQUE,
    password_hash NVARCHAR(128) NOT NULL,
    active_status BIT NOT NULL CONSTRAINT DF_app_user_active_status DEFAULT 1,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_app_user_created_at DEFAULT SYSUTCDATETIME()
);
GO

CREATE TABLE dbo.product (
    product_id INT IDENTITY(1,1) PRIMARY KEY,
    product_name NVARCHAR(150) NOT NULL,
    category NVARCHAR(100) NOT NULL,
    description NVARCHAR(500) NULL,
    unit_price DECIMAL(18,2) NOT NULL,
    eco_rating DECIMAL(3,1) NOT NULL,
    active_status BIT NOT NULL CONSTRAINT DF_product_active_status DEFAULT 1,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_product_created_at DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 NOT NULL CONSTRAINT DF_product_updated_at DEFAULT SYSUTCDATETIME(),
    CONSTRAINT CK_product_unit_price CHECK (unit_price >= 0),
    CONSTRAINT CK_product_eco_rating CHECK (eco_rating >= 0 AND eco_rating <= 5)
);
GO

CREATE TABLE dbo.client (
    client_id INT IDENTITY(1,1) PRIMARY KEY,
    client_name NVARCHAR(150) NOT NULL,
    contact_person NVARCHAR(120) NULL,
    phone NVARCHAR(30) NOT NULL,
    email NVARCHAR(120) NULL UNIQUE,
    address_line1 NVARCHAR(180) NOT NULL,
    address_line2 NVARCHAR(180) NULL,
    city NVARCHAR(100) NOT NULL,
    state NVARCHAR(100) NULL,
    postal_code NVARCHAR(20) NULL,
    active_status BIT NOT NULL CONSTRAINT DF_client_active_status DEFAULT 1,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_client_created_at DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 NOT NULL CONSTRAINT DF_client_updated_at DEFAULT SYSUTCDATETIME()
);
GO

CREATE TABLE dbo.inventory (
    inventory_id INT IDENTITY(1,1) PRIMARY KEY,
    product_id INT NOT NULL UNIQUE,
    quantity_on_hand INT NOT NULL CONSTRAINT DF_inventory_quantity_on_hand DEFAULT 0,
    reorder_level INT NOT NULL CONSTRAINT DF_inventory_reorder_level DEFAULT 10,
    last_stock_update DATETIME2 NOT NULL CONSTRAINT DF_inventory_last_stock_update DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_inventory_product FOREIGN KEY (product_id) REFERENCES dbo.product(product_id),
    CONSTRAINT CK_inventory_quantity_on_hand CHECK (quantity_on_hand >= 0),
    CONSTRAINT CK_inventory_reorder_level CHECK (reorder_level >= 0)
);
GO

CREATE TABLE dbo.stock_in_history (
    stockin_id INT IDENTITY(1,1) PRIMARY KEY,
    product_id INT NOT NULL,
    supplier_name NVARCHAR(150) NOT NULL,
    quantity_added INT NOT NULL,
    stockin_date DATE NOT NULL CONSTRAINT DF_stock_in_history_stockin_date DEFAULT CAST(GETDATE() AS DATE),
    remarks NVARCHAR(300) NULL,
    CONSTRAINT FK_stock_in_history_product FOREIGN KEY (product_id) REFERENCES dbo.product(product_id),
    CONSTRAINT CK_stock_in_history_quantity_added CHECK (quantity_added > 0)
);
GO

CREATE TABLE dbo.delivery_agent (
    agent_id INT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(150) NOT NULL,
    phone NVARCHAR(30) NOT NULL,
    email NVARCHAR(120) NULL UNIQUE,
    vehicle_type NVARCHAR(80) NOT NULL,
    vehicle_number NVARCHAR(40) NOT NULL UNIQUE,
    license_number NVARCHAR(60) NOT NULL UNIQUE,
    active_status BIT NOT NULL CONSTRAINT DF_delivery_agent_active_status DEFAULT 1,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_delivery_agent_created_at DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 NOT NULL CONSTRAINT DF_delivery_agent_updated_at DEFAULT SYSUTCDATETIME()
);
GO

CREATE TABLE dbo.customer_order (
    order_id INT IDENTITY(1,1) PRIMARY KEY,
    client_id INT NOT NULL,
    order_date DATE NOT NULL CONSTRAINT DF_customer_order_order_date DEFAULT CAST(GETDATE() AS DATE),
    status NVARCHAR(30) NOT NULL,
    subtotal DECIMAL(18,2) NOT NULL CONSTRAINT DF_customer_order_subtotal DEFAULT 0,
    tax DECIMAL(18,2) NOT NULL CONSTRAINT DF_customer_order_tax DEFAULT 0,
    total_amount DECIMAL(18,2) NOT NULL CONSTRAINT DF_customer_order_total_amount DEFAULT 0,
    notes NVARCHAR(500) NULL,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_customer_order_created_at DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_customer_order_client FOREIGN KEY (client_id) REFERENCES dbo.client(client_id),
    CONSTRAINT CK_customer_order_status CHECK (status IN ('Pending', 'Confirmed', 'Packed', 'Dispatched', 'Delivered', 'Cancelled')),
    CONSTRAINT CK_customer_order_subtotal CHECK (subtotal >= 0),
    CONSTRAINT CK_customer_order_tax CHECK (tax >= 0),
    CONSTRAINT CK_customer_order_total_amount CHECK (total_amount >= 0)
);
GO

CREATE TABLE dbo.order_item (
    order_item_id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(18,2) NOT NULL,
    line_total DECIMAL(18,2) NOT NULL,
    CONSTRAINT FK_order_item_order FOREIGN KEY (order_id) REFERENCES dbo.customer_order(order_id) ON DELETE CASCADE,
    CONSTRAINT FK_order_item_product FOREIGN KEY (product_id) REFERENCES dbo.product(product_id),
    CONSTRAINT CK_order_item_quantity CHECK (quantity > 0),
    CONSTRAINT CK_order_item_unit_price CHECK (unit_price >= 0),
    CONSTRAINT CK_order_item_line_total CHECK (line_total >= 0)
);
GO

CREATE TABLE dbo.delivery_assignment (
    assignment_id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL UNIQUE,
    agent_id INT NOT NULL,
    assigned_date DATE NOT NULL CONSTRAINT DF_delivery_assignment_assigned_date DEFAULT CAST(GETDATE() AS DATE),
    scheduled_delivery_date DATE NOT NULL,
    delivery_status NVARCHAR(30) NOT NULL,
    remarks NVARCHAR(300) NULL,
    CONSTRAINT FK_delivery_assignment_order FOREIGN KEY (order_id) REFERENCES dbo.customer_order(order_id),
    CONSTRAINT FK_delivery_assignment_agent FOREIGN KEY (agent_id) REFERENCES dbo.delivery_agent(agent_id),
    CONSTRAINT CK_delivery_assignment_status CHECK (delivery_status IN ('Assigned', 'Out for Delivery', 'Delivered', 'Failed', 'Returned'))
);
GO

CREATE INDEX IX_product_name ON dbo.product(product_name);
CREATE INDEX IX_client_name ON dbo.client(client_name);
CREATE INDEX IX_delivery_agent_name ON dbo.delivery_agent(full_name);
CREATE INDEX IX_customer_order_date_status ON dbo.customer_order(order_date, status);
CREATE INDEX IX_stock_in_history_date ON dbo.stock_in_history(stockin_date);
GO

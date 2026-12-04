# Pharmacy Management System

A desktop program (Java Swing) for a pharmacist: keep the medicine inventory, watch stock and expiry dates, and make sales.

![Overview](screenshot-overview.png)

![Add medicine dialog over the Medicines view](screenshot-dialog.png)

![Sales](screenshot-sales.png)

## What it does

The window has a left sidebar (Overview, Medicines, Sales) and a header with the current view title, the search field and "Logged in: Pharmacist". The sidebar switches the content area (one window, three views).

- **Overview**: the four dashboard cards, a bar chart of sales for the last 7 days, the top three selling medicines, a "Needs attention" list (low stock, out of stock, expiring soon, expired) and today's latest sales.
- **Medicines**: the toolbar (Add Medicine, Edit, Delete, Search, Sell, Refresh, Sales Report) and the inventory table.
- **Sales**: today's sales and the New sale panel (cart and Checkout).


- **Dashboard cards** (Overview): total medicines, low stock count, expiring soon count, today's sales total.
- **Inventory table**: name, category, price, quantity, expiry date and a colour-coded status (OK, Low stock, Expires soon, Out of stock, Expired). The status is calculated from the data, it is never stored.
- **Add Medicine / Edit / Delete**: Add and Edit open a small form dialog. Delete asks for confirmation.
- **Sell** (toolbar): select a row, press Sell, enter the quantity. The stock goes down immediately and the sale is recorded. For several medicines in one sale, use the New sale panel instead.
- **Search**: type part of a name in the header search field and press Search or Enter (it switches to the Medicines view). An empty search, or Refresh, shows everything.
- **Sales Report**: lists today's sales and their total.
- **New sale panel** (Sales view): type a medicine name (a part of the name is enough if only one medicine matches), a quantity, press Add to put it in the cart. Remove deletes the selected cart line. Checkout reduces the stock, records the sale and clears the cart.
- **Status bar**: the last action, live warnings (low stock, out of stock, expiring soon, expired) and "Saved automatically".
- Data is saved in the background after every change to `medicines.csv` and `sales.csv` (in the folder the program runs from) and loaded when the program starts.

## Rules (validation)

- Name and category are required and cannot contain a comma. Price must be a number above 0. Quantity must be a whole number, not negative. Expiry must look like `2027-03-31`.
- A medicine that is already expired cannot be added. A name that already exists (ignoring upper/lower case) cannot be added twice.
- Status rules, in this order: Expired (date passed), Out of stock (quantity 0), Expires soon (within 30 days), Low stock (quantity under 10), otherwise OK.
- A sale needs: an existing medicine, quantity above 0, not expired, and not more than the stock (counting what is already in the cart). Checkout re-checks everything before changing anything, so a sale is all or nothing.

## Classes

| File | Responsibility |
|---|---|
| `PharmacyApp` | Entry point: loads saved data, opens the window on the Swing thread. |
| `Medicine` | One medicine. Immutable. Calculates its own status. |
| `StockStatus` | Enum of the five statuses with their label and colour. |
| `CartItem` | One line in the sale cart (name, quantity, unit price). |
| `SaleRecord` | One finished sale line (time, medicine, quantity, amount). |
| `PharmacyInventory` | All the business logic: add, update, remove, search, stock checks, checkout, counts and today's sales. No GUI code. Uses `ArrayList` and `HashMap`. |
| `InventoryStorage` | Reads and writes the two CSV files; writing is done with `CompletableFuture`. |
| `PharmacyFrame` | The main window and everything on it. |
| `DashboardCard` | One of the four cards at the top. |
| `MedicineDialog` | The Add / Edit form with its validation. |
| `PillRenderer` | Table cell renderer: draws the Status and Quantity cells as small coloured pills. |
| `RowRenderer`, `HeaderRenderer` | Table renderers for normal cells (alternating row tint) and the header. |
| `Ui` | Small helpers: style a table, a text field, wrap a table in a clean scroll pane, tint a colour. |
| `RoundedButton` | Custom-painted button (primary, secondary, sidebar styles; the sidebar ones also draw a small icon). |
| `RoundedPanel` | White card with rounded corners, a hairline border and a soft shadow (three translucent rounded rectangles). |
| `IconChip` | The small icon square on each dashboard card, drawn with `Graphics2D`. |
| `StockDonutPanel` | The "Stock summary" donut chart, drawn with `Arc2D`. |
| `NavListener` | Sidebar item: switches the content area to its view. |
| `SalesChartPanel` | Draws the 7-day sales bar chart with `paintComponent` and `Graphics2D`. |
| `TopSellingPanel` | Draws the top three selling medicines with proportional bars. |
| `AttentionPanel` | Draws the "Needs attention" list with coloured dots. |
| `Theme` | All colours, sizes and fonts in one place (light neutral palette, teal only for key elements). Fonts come from `Theme.font(style, size)` and `Theme.heading(size)`: Inter loaded from the `fonts` folder with `Font.createFont`; if the files are missing it falls back to Segoe UI, then Dialog. |
| `UserChip` | The avatar + name chip in the header. |
| `PlaceholderField` | Text field that shows the grey hint "Search medicine..." while empty and not focused. |
| `AddMedicineListener`, `EditMedicineListener`, `DeleteMedicineListener`, `SearchListener`, `SellListener`, `RefreshListener`, `SalesReportListener`, `AddToCartListener`, `RemoveFromCartListener`, `CheckoutListener` | One `ActionListener` class per button. |

## Course topics used

Event handling with separate `ActionListener` classes, `ArrayList`, `HashMap`, and `CompletableFuture` for saving. The window uses Swing (`JFrame`, `JTable`) because AWT has no table component.

## Sample data on first run

The program starts with a sample dataset: 15 medicines that cover every status (6 OK, 3 Low stock, 2 Out of stock, 2 Expires soon, 2 Expired) and 20 sales over the last 7 days (3 of them today), so the dashboard is filled on the first run. It is created only when `medicines.csv` does not exist yet, by one method, `PharmacyApp.addFirstRunSampleData`, called once from `main`, and it is saved through the normal save path. Expiry dates are relative to today, so the statuses stay correct whenever it runs. Delete `medicines.csv` and `sales.csv` to get it again. To start empty instead, delete the call in `main` and delete the two files.

The Add dialog refuses a medicine that is already expired (a rule on purpose: a pharmacy should not stock expired medicine). So the seed is the only source of the two Expired rows.

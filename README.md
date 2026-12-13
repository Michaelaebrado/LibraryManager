# Personal Library Manager

## Overview:

- **Name:** Michaela Ebrado
- **Section and Course:** G7 CSIT227
- This is a small Java Swing program for cataloguing the books and magazines you own. You can record the new items, look them up, fix the mistakes, lend them out and take them off the list. I made it as the final project for CSIT227 to practice object-oriented programming in a real GUI.

## Preview:

![Main window of the app](docs/screenshot.png)
![Class diagram](docs/uml.png)

## What the App Does:

- **Catalogue items:** A form at the top of the window takes the details of a new book or magazine. Picking the type switches the form between author and genre fields (books) and publisher and issue number fields (magazines).
- **Change or remove entries:** Click a row, adjust the form and press Update Selected, or press Delete and confirm in the pop-up. If the new values are invalid, the old entry stays as it was.
- **Find things quickly:** The search box matches part of a title or an author name regardless of capital letters. Show All restores the complete list.
- **Lend and receive items:** Borrow asks who is taking the item. Return marks it available again. Lending an item that is already out, or returning one that is on the shelf, produces a short message.
- **Inspect an entry:** Double-click a row to see everything stored about it, including who currently has it.
- **Reorder the table:** Click any column title to sort by it. Buttons still act on the row you picked.
- **Keep your data:** The File menu can save the library to a text file, load one back, or exit the program. A file that is missing or badly formatted triggers an error message instead of a crash.

## Rules for Input:

- A title cannot be left blank, and neither can an author (or publisher).
- The year has to be a whole number between 1450 and this year.
- A magazine issue number has to be a positive whole number.
- A borrower name cannot be blank.
- Anything that breaks these rules opens an error dialog, and the app carries on.

## Getting Started:

All you need JDK 17 or newer. IntelliJ IDEA is convenient but not required.

**Using IntelliJ IDEA:**

1. Open the `LibraryManager` folder as a project.
2. Find `src/com/library/Main.java`.
3. Click the green arrow next to the `main` method.

**Using a macOS or Linux terminal:**

```bash
mkdir -p out
javac -d out $(find src -name '*.java')
java -cp out com.library.Main
```

**Using Windows PowerShell:**

```powershell
mkdir -Force out
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out com.library.Main
```

## Code Structure:

```
LibraryManager/
├── src/com/library/
│   ├── Main.java
│   ├── model/
│   │   ├── LibraryItem.java
│   │   ├── Borrowable.java
│   │   ├── Book.java
│   │   └── Magazine.java
│   ├── service/
│   │   └── Library.java
│   └── ui/
│       ├── MainFrame.java
│       └── ItemFormPanel.java
├── docs/
│   ├── screenshot.png
│   └── uml.png
├── .gitignore
└── README.md
```

The code is split into three layers. The `model` package describes the items, `service` stores and searches them inside an `ArrayList`, and `ui` draws the window (`MainFrame`) and the add/edit form (`ItemFormPanel`). The window keeps no list of its own and always requests items from `Library` when it needs to show them.

## OOP Principles:

- **Abstraction:** `LibraryItem` cannot be instantiated. It holds the shared id, title, year and borrowing state, and leaves `getDetails()`, `getCreator()`, `getCategory()` and `getType()` for subclasses to define.
- **Inheritance:** `Book` and `Magazine` both extend `LibraryItem`. A book adds an author and genre, while a magazine adds a publisher and issue number.
- **Encapsulation:** Fields are private and reached through getters and setters. The setters throw an `IllegalArgumentException` when given bad data, so an item can never hold an invalid value.
- **Polymorphism:** The double-click handler holds a `LibraryItem` and calls `getDetails()`. Java runs the `Book` or `Magazine` version depending on the real object.
- **Interface:** `Borrowable` lists `borrow(String)`, `returnItem()` and `isBorrowed()`. `LibraryItem` implements it, which makes every book and magazine lendable.

## Reflection:

I have learned that a lot of trials and errors in this project. The most challenging part for me was trying to get the data and table to be in sync. For example that I started by having column sort and search filter. The row number that the JTable was returning to me no longer matched the library list index. I would then try to delete or borrow something after sorting. It would be off by what I was trying to delete/borrow. It took a lot of trial and error but I did eventually added an ID column and then used convertRowIndexToModel and I could now find the right row. I learned from that bug that the GUI is for display purposes and it does not own the data. You can filter or sort your list however you like. It will not effect your data.

I also learned that to validate in the model. I have validation in my form for the empty title or non numeric year. And a friendly message to the user. I also have setters for the LibraryItem, Book, Magazine. They throw IllegalArgumentException. So even if you have an invalid line in your save file you are not going to end up with an invalid object. I also learned that when loading to load everything into a temp list first until everything is parsed correctly, I don't update the library.

Here's what I learned that during my time and trial and errors:

Abstract LibraryItem. getDetails and getType. = abstraction.
Inheritance. Book and Magazine extend from LibraryItem and have their own fields.
Encapsulation. Private fields and setters. They prevent invalid setting.
Polymorphism. When it double click on a row it calls getDetails on a reference to LibraryItem. It will then just --execute the right sub class version.
Borrowable interface implemented for LibraryItem so that I can use the same borrow and return code for book and Magazine.
If I had more time I would just add due date for borrowed items. I could also display overdue ones in a different color.
This project was a lot of trials and errors for me. It was kinda frustrating at times, working through all the problems and getting it to work and it helped me to understand my code.

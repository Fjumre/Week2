A simple Blackjack game built with Java Swing.  
This version supports:

- Multiple players (1–4 players).
- Split function (each player can split once, creating up to 2 hands).
- Graphical interface with card images.
- Dealer follows standard Blackjack rules (hits until 17+).
- Game flow with Hit, Stay, Split, Nex*, and Play Again buttons.

How to Run

1. Clone or download this project.
2. Make sure you have **Java 8 or later** installed.
3. Place a folder named `cards` in the same package or classpath with PNG card images:
- Card filenames follow the format: `Value-Type.png`  
  Example:  
  - `A-H.png` → Ace of Hearts  
  - `10-S.png` → Ten of Spades  
  - `Q-D.png` → Queen of Diamonds  
  - `K-C.png` → King of Clubs  
- `Back.png` is the back of the dealer’s hidden card.

4. Compile and run:

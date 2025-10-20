grammar FormalGrammar;

AND : 'and' ;
OR : 'or' ;
NOT : 'not' ;
EQ : '=' ;
SWIRLY: '~';
COMMA : ',' ;
SEMI : ';' ;
COLN : ':' ;
LPAREN : '(' ;
RPAREN : ')' ;
LCURLY : '{' ;
RCURLY : '}' ;
LSQUARE : '[' ;
RSQUARE : ']' ;
RETURNTYPE: 'ReturnType' | 'Returntype' | 'returntype' | 'RETURNTYPE';
SLAY: 'Slay' | 'slay' | 'SLAY' ;
CLASS: 'HouseOf' | 'Houseof';
MAIN: 'ballroom' | 'Ballroom';
CONSTRUCTOR: 'Mix' | 'mix' | 'MIX';
DECONSTRUCTOR: 'Pour' | 'pour' | 'POUR';
COMPARATOR: '==' | '<>' | '>=' | '<=' | '>' | '<'  ;
OPERATIONS: '**' | '+=' | '+' | '-=' | '-' | '*=' | '*' | '/=' | '/' | '%';
TYPES: 'int' | 'string' | 'Array' | 'void' |'double' | 'boolean'; //NAMES of all the types. NOT what the types represent.
INT : '-'?[0-9]+ ;
DOUBLE : '-'?[0-9]+'.'[0-9]+ ;
STRING : '"' (~["\\\r\n] | '\\' .)* '"' ;
TRUE: 'true';
FALSE: 'false';
ID: [a-zA-Z_0-9]+ ;
WS: [ \t\n\r\f]+ -> skip ;
LINE_COMMENT : 'PS:' ~[\n]* -> skip;
BLOCK_COMMENT : 'PS[:' .*? ':]' -> skip;



//Parser rules

program : (main | statement)* ; //Make this the start rule in order to run all examples

// Console
print: 'gossip' LPAREN expr RPAREN SEMI;
addToPrint: 'give' LPAREN expr RPAREN; //Use give to add declared variables into gossip

// Returning values
return: SLAY expr SEMI;

// Defining functions
func: 'Shh!'? 'Serve' ID LPAREN multiParamFunc? RETURNTYPE TYPES RPAREN LCURLY statement* RCURLY;
multiParamFunc: param (COMMA param)* COLN; //Parameter list with 1 or more arguments - ':' only required if there's parameters
param : (TYPES|ID) ID // i.e. string, int, boolean
      |'Array' ID LSQUARE (INT COLN TYPES | TYPES) RSQUARE
      ;

// Calling functions in xoxo
callingFunc: ID LPAREN argumentList? RPAREN;
argumentList: expr (COMMA expr)* ;
expr
    : ID LSQUARE expr RSQUARE
    | arrayEle //i.e. a[1]
    | expr '.' CONSTRUCTOR LPAREN argumentList? RPAREN
    | expr '.' ID LPAREN argumentList? RPAREN
    | expr '.' ID // i.e. a.size
    | 'spill' LPAREN expr RPAREN
    | 'listen' LPAREN expr RPAREN
    | addToPrint
    | callingFunc
    | expr OPERATIONS expr
    | expr AND expr
    | expr OR expr
    | NOT expr
    | LPAREN expr RPAREN
    | LSQUARE (expr (COMMA expr)*)? RSQUARE // i.e. [1,2,3] in a
    | DOUBLE
    | INT
    | STRING
    | TRUE
    | FALSE
    | ID
    ;

// For loops in xoxo
forLoop : 'repeatAfterMe' LPAREN ID EQ INT SEMI condition RPAREN 'do'
            LCURLY statement* RCURLY
           'encore' LPAREN ID OPERATIONS INT RPAREN SEMI ;

// While loops
whileLoop : 'until' LPAREN condition RPAREN 'do'
            LCURLY statement* RCURLY ;

// Branching
ifStatement
    : 'if' LPAREN condition RPAREN 'then' LCURLY statement* RCURLY
      ('or if' LPAREN condition RPAREN 'then' LCURLY statement* RCURLY)*
      ('or else' LCURLY statement* RCURLY)?
    ;

// Arrays
array: 'Array' ID LSQUARE ((INT COLN TYPES) | (TYPES)) RSQUARE;
arrayEle: ID LSQUARE INT RSQUARE;

// Constructor + Deconstructor
constructor : CONSTRUCTOR LPAREN constParams? RPAREN LCURLY statement+ RCURLY;
constParams: param(COMMA param)*;
deconstructor : DECONSTRUCTOR LPAREN constParams? RPAREN LCURLY statement+ RCURLY;

// Classes (Houses) in xoxo - includes inheritance
houses: 'Shh!'? CLASS ID ('childOf' SWIRLY ID(COMMA ID)*)?LCURLY
    statement*
    constructor?
    statement*
    deconstructor?
    statement*
 RCURLY;

objectDeclaration: ID ID EQ 'new' ID LPAREN argumentList? RPAREN SEMI;
methodCall: expr '.' ID LPAREN argumentList? RPAREN SEMI;

// Composites (Cocktails)
composite: 'Shh!'? 'Cocktail' ID LCURLY
    (declaration SEMI
    | constructor
    | deconstructor)*
RCURLY;

// Conditionals
condition : expr (COMPARATOR | EQ) expr ;

// Any line statements
statement
    : lineComment
    | blockComment
    | houses
    | func
    | composite
    | objectDeclaration
    | methodCall
    | callingFunc SEMI
    | forLoop
    | whileLoop
    | ifStatement
    | print
    | declaration SEMI
    | return
    | expr EQ expr SEMI
    | expr SEMI
    ;

// Declaring variables
declaration
    : TYPES ID EQ expr                             // int grade = ...
    | TYPES ID                                     // int grade;
    | 'Shh!'? TYPES ID EQ expr                     // Shh! int grade = ...
    | 'Shh!'? TYPES ID                             // Shh! int grade;
    | ID ID                                        // e.g., Array iconList;
    | ID EQ expr                                   // assignment (if already declared)
    | ID OPERATIONS expr                           // e.g., x += 1;
    | 'Shh!'? array (EQ LSQUARE (expr (COMMA expr)*)? RSQUARE)? // array field
    | arrayEle EQ expr                             // a[0] = ...
    ;


//Creating Main/ballroom
main: MAIN LPAREN (param(COMMA param)*)? RPAREN
        LCURLY statement* RCURLY;

// Commenting
lineComment : LINE_COMMENT ;
blockComment : BLOCK_COMMENT ;
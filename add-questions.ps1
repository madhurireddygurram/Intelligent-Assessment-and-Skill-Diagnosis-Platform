
$baseUrl = "http://localhost:8080/api/questions"

# Check existing questions first
$existing = Invoke-RestMethod -Uri "$baseUrl/exam/1" -Method Get

if (@($existing).Count -ne 2) {
    Write-Host "Expected 2 existing Java questions. Found $(@($existing).Count). Stopping to avoid duplicates." -ForegroundColor Red
    exit
}

$questions = @(
    @{ examId=1; questionText="Which of these is a primitive data type in Java?"; optionA="String"; optionB="int"; optionC="Array"; optionD="Object"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="Which method is the entry point of a Java application?"; optionA="start()"; optionB="run()"; optionC="main()"; optionD="init()"; correctOption="C"; marks=1 },
    @{ examId=1; questionText="Which keyword creates an object in Java?"; optionA="class"; optionB="new"; optionC="this"; optionD="static"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="Which keyword prevents a method from being overridden?"; optionA="static"; optionB="final"; optionC="private"; optionD="abstract"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="Which OOP concept allows one interface to have multiple implementations?"; optionA="Encapsulation"; optionB="Polymorphism"; optionC="Compilation"; optionD="Iteration"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="Which access modifier provides the widest visibility?"; optionA="private"; optionB="protected"; optionC="public"; optionD="default"; correctOption="C"; marks=1 },
    @{ examId=1; questionText="Which keyword refers to the current object?"; optionA="super"; optionB="this"; optionC="static"; optionD="final"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="Which keyword calls a parent class constructor?"; optionA="this"; optionB="parent"; optionC="super"; optionD="base"; correctOption="C"; marks=1 },
    @{ examId=1; questionText="Which collection does not allow duplicate elements?"; optionA="List"; optionB="ArrayList"; optionC="Set"; optionD="Vector"; correctOption="C"; marks=1 },
    @{ examId=1; questionText="Which exception occurs when an integer is divided by zero?"; optionA="IOException"; optionB="ArithmeticException"; optionC="NullPointerException"; optionD="ClassNotFoundException"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="Which block generally executes after try-catch whether an exception occurs or not?"; optionA="final"; optionB="finally"; optionC="throw"; optionD="static"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="Which keyword is used when a class implements an interface?"; optionA="extends"; optionB="implements"; optionC="inherits"; optionD="super"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="Which Java feature combines data and methods into a single unit?"; optionA="Inheritance"; optionB="Encapsulation"; optionC="Polymorphism"; optionD="Iteration"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="Which loop executes its body at least once?"; optionA="for"; optionB="while"; optionC="do-while"; optionD="enhanced for"; correctOption="C"; marks=1 },
    @{ examId=1; questionText="Which class is commonly used to read keyboard input?"; optionA="Scanner"; optionB="Printer"; optionC="FileWriter"; optionD="Thread"; correctOption="A"; marks=1 },
    @{ examId=1; questionText="Which JDBC interface represents a database connection?"; optionA="Statement"; optionB="ResultSet"; optionC="Connection"; optionD="Driver"; correctOption="C"; marks=1 },
    @{ examId=1; questionText="Which SQL command retrieves records from a table?"; optionA="INSERT"; optionB="SELECT"; optionC="DELETE"; optionD="UPDATE"; correctOption="B"; marks=1 },
    @{ examId=1; questionText="What is the default value of an instance variable of type int in Java?"; optionA="1"; optionB="-1"; optionC="0"; optionD="null"; correctOption="C"; marks=1 }
)

foreach ($q in $questions) {
    try {
        $body = $q | ConvertTo-Json
        Invoke-RestMethod -Uri $baseUrl -Method Post -ContentType "application/json" -Body $body | Out-Null
        Write-Host "Added: $($q.questionText)" -ForegroundColor Green
    }
    catch {
        Write-Host "Error adding: $($q.questionText)" -ForegroundColor Red
        Write-Host $_.Exception.Message
        exit
    }
}

# Verify final count
$final = Invoke-RestMethod -Uri "$baseUrl/exam/1" -Method Get
Write-Host "`nFinal Java question count: $(@($final).Count)" -ForegroundColor Cyan

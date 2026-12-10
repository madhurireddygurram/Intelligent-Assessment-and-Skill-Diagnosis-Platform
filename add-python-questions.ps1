
$baseUrl = "http://localhost:8080/api/questions"

# Check existing Python questions
$existing = Invoke-RestMethod -Uri "$baseUrl/exam/2" -Method Get

if (@($existing).Count -ne 0) {
    Write-Host "Expected 0 existing Python questions. Found $(@($existing).Count). Stopping to avoid duplicates." -ForegroundColor Red
    exit
}

$questions = @(
    @{ examId=2; questionText="Which symbol is used for single-line comments in Python?"; optionA="//"; optionB="#"; optionC="/*"; optionD="--"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="Which of the following is a mutable data type in Python?"; optionA="Tuple"; optionB="String"; optionC="List"; optionD="Integer"; correctOption="C"; marks=1 },
    @{ examId=2; questionText="Which function displays output in Python?"; optionA="echo()"; optionB="print()"; optionC="display()"; optionD="output()"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="Which keyword is used to define a function in Python?"; optionA="function"; optionB="define"; optionC="def"; optionD="fun"; correctOption="C"; marks=1 },
    @{ examId=2; questionText="What is the output of len('Python')?"; optionA="5"; optionB="6"; optionC="7"; optionD="8"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="Which data structure stores key-value pairs?"; optionA="List"; optionB="Tuple"; optionC="Dictionary"; optionD="Set"; correctOption="C"; marks=1 },
    @{ examId=2; questionText="Which brackets are used to create a tuple?"; optionA="[]"; optionB="{}"; optionC="()"; optionD="//"; correctOption="C"; marks=1 },
    @{ examId=2; questionText="Which operator is used for exponentiation in Python?"; optionA="^"; optionB="**"; optionC="//"; optionD="%"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="Which keyword is used for an additional condition after if?"; optionA="elseif"; optionB="elif"; optionC="otherwise"; optionD="switch"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="Which loop is commonly used to iterate over a sequence?"; optionA="repeat"; optionB="foreach"; optionC="for"; optionD="do-while"; correctOption="C"; marks=1 },
    @{ examId=2; questionText="What is the index of the first element in a Python list?"; optionA="0"; optionB="1"; optionC="-1"; optionD="2"; correctOption="A"; marks=1 },
    @{ examId=2; questionText="Which method adds an element to the end of a list?"; optionA="add()"; optionB="append()"; optionC="insertEnd()"; optionD="push()"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="Which keyword is used to create a class in Python?"; optionA="object"; optionB="class"; optionC="struct"; optionD="define"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="Which keyword is used to handle exceptions in Python?"; optionA="catch"; optionB="except"; optionC="error"; optionD="handle"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="Which keyword is used to inherit from a parent class in Python?"; optionA="extends"; optionB="inherits"; optionC="class"; optionD="superclass"; correctOption="C"; marks=1 },
    @{ examId=2; questionText="Which function converts a string into an integer?"; optionA="str()"; optionB="float()"; optionC="int()"; optionD="bool()"; correctOption="C"; marks=1 },
    @{ examId=2; questionText="Which file mode opens a file for reading?"; optionA="w"; optionB="a"; optionC="r"; optionD="x"; correctOption="C"; marks=1 },
    @{ examId=2; questionText="Which keyword is used to import a module?"; optionA="include"; optionB="import"; optionC="using"; optionD="require"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="Which SQL command adds a new row to a table?"; optionA="SELECT"; optionB="INSERT"; optionC="UPDATE"; optionD="DELETE"; correctOption="B"; marks=1 },
    @{ examId=2; questionText="What is the result of 10 // 3 in Python?"; optionA="3.33"; optionB="3"; optionC="1"; optionD="4"; correctOption="B"; marks=1 }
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

$final = Invoke-RestMethod -Uri "$baseUrl/exam/2" -Method Get
Write-Host "`nFinal Python question count: $(@($final).Count)" -ForegroundColor Cyan

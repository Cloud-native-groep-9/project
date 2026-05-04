# project Finance Tracker

<u><h2>BackEnd</h2></U>
<ol>
    <li>
        <b>Create docker image:</b><br>
        - docker compose -f docker-compose.yml down -v  --remove-orphans<br>
        - docker compose -f docker-compose.yml up -d
    </li>
    <li>
        <b>Setup db:</b><br>
        - <a href="https://localhost:8081/_explorer/index.html">https://localhost:8081/_explorer/index.html</a> (firefox recommended)<br>
        - database name = finance-tracker <br>
        - containers:<br>
        name = users | partition key = /id <br>
        name = wallets | partition key = /id <br>
        name = transactions | partition key = /id <br>
        name = wallet_invites | partition key = /id <br>
    </li>
    <li>
        <b>Grand permissions local cosmos:</b><br>
        curl -k https://localhost:8081/_explorer/emulator.pem > emulator.pem && keytool -importcert -file emulator.pem -keystore "%JAVA_HOME%\lib\security\cacerts" -alias cosmos-emulator -storepass changeit -noprompt 
    </li>
    <li>
        <b>application-local.properties:</b><br>
        cosmos.uri=https://localhost:8081<br>
        cosmos.key=YOUR PRIMARY KEY FROM LOCAL COSMOS EMULATER<br>
        cosmos.database=finance-tracker<br>
        <br>
        logging.level.com.azure.cosmos=WARN<br>
        logging.level.com.azure.cosmos.implementation=WARN<br>
    </li>
    <li>
        <b>run backend</b><br>
    </li>
    <li>
        <b>Verify</b><br>
        - <a href="http://localhost:8080/status">http://localhost:8080/status</a>
    </li>
</ol><br>
<u><h2>BackEnd</h2></U>
<ol>
    <li>
        <b>Install</b><br>
        - npm i
    </li>
    <li>
        <b>Run</b><br>
        - nmp run dev
    </li>
</ol>
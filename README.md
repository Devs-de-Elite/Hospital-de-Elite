# Hospital-de-Elite
Trabalho Glender PM

## UML
![UML](docs/DiagramaSprint2.jpg)

## CRC
[CRC](<docs/Cartões CRC.pdf>)

## Banco de dados

O projeto usa o MongoDB Atlas. A coleção de atendimentos reúne consultas de rotina, consultas especializadas, emergências e procedimentos cirúrgicos. O modelo de documentos acomoda os campos de cada modalidade, como motivo, especialidade, prioridade e sala cirúrgica. O Spring Data MongoDB integra o banco aos repositórios da API. Os atendimentos mantêm referências aos pacientes e aos profissionais cadastrados.

## Executar no Windows

Use o JDK 25 e um usuário do Atlas com permissão de leitura e escrita no banco indicado na URI. Autorize no Atlas o IP da máquina que vai executar o backend.

Na raiz do projeto, configure a URI e execute o Spring Boot na mesma janela do Windows PowerShell 5.1 ou superior.

```powershell
$uriSegura = Read-Host "Cole a URI completa do Atlas" -AsSecureString
$env:MONGODB_URI = [System.Net.NetworkCredential]::new('', $uriSegura).Password
.\mvnw.cmd spring-boot:run
```

Mantenha a URI com credenciais na variável de ambiente.

Em outro terminal, use o Node.js 22.12 ou superior e inicie o frontend.

```powershell
cd frontend
npm ci
npm run dev
```

Abra [http://localhost:5173](http://localhost:5173). A API usa a porta 8080.

## Verificar a persistência

Em **Quartos**, cadastre um quarto fictício com um número livre. No Data Explorer do Atlas, selecione o banco da URI e filtre a coleção **quartos** por esse número. Reinicie o Spring Boot e confira se o registro continua aparecendo na tela e em `GET /api/quartos`. O `id` da resposta deve corresponder ao `_id` no Atlas.

Na raiz do projeto, execute a suíte automatizada com `.\mvnw.cmd test`.

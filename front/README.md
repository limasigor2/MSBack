# MS Form

## Desenvolvimento

Na pasta `front`, instale as dependências com `npm ci` e execute `npm run dev`.
O servidor Vite encaminha `/api` para `http://localhost:8080`, onde a API deve
estar em execução. Para alterar esse endereço, defina `API_PROXY_TARGET` no
ambiente ou em `front/.env.local` e reinicie o Vite.

O login envia e-mail e senha à API. O token permanece apenas na memória da página
e é descartado ao sair, expirar ou recarregar a página. Após o login, a tela
administrativa é apresentada somente ao perfil ADMIN e permite cadastrar gerentes
ou técnicos (funcionários), escolhendo o perfil e informando nome, e-mail e telefone. O perfil MANAGER vê seus times e pode criar, renomear
e excluir times. A tela de detalhes lista os funcionários do time (removidos pelo ícone
de lixeira) e permite pesquisar outros já cadastrados, selecioná-los e incluí-los com o
botão Salvar (o
cadastro de funcionários é exclusivo do ADMIN). O perfil no token apenas orienta a interface; a API
valida o token e aplica a autorização. A API não define senha para a pessoa criada; as
credenciais devem ser provisionadas pelo processo operacional do backend.

Em produção, configure o servidor que hospeda o front para encaminhar `/api`
para o backend na mesma origem. O proxy do Vite funciona somente em desenvolvimento;
use HTTPS para proteger as credenciais e o token em trânsito.

Execute `npm run build` para verificar os tipos e gerar a versão de produção, e
`npm run lint` para verificar o código.
Para executar os testes dos serviços, use `npm test`.

## React + Vite

This template provides a minimal setup to get React working in Vite with HMR and some ESLint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Oxc](https://oxc.rs)
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/)

## React Compiler

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the ESLint configuration

If you are developing a production application, we recommend using TypeScript with type-aware lint rules enabled. Check out the [TS template](https://github.com/vitejs/vite/tree/main/packages/create-vite/template-react-ts) for information on how to integrate TypeScript and [`typescript-eslint`](https://typescript-eslint.io) in your project.

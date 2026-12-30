# Deferred work

## Expiração da sessão descarta trabalho não salvo do editor

- **Origem:** story 1.2 do épico `epic-cadastro-formularios` (2026-12-30).
- **Evidência:** o token dura 900 s (`back/src/main/java/com/ntr/MSForm/auth/TokenService.java`). Na expiração (`front/src/App.tsx`) ou em uma resposta `401` (`front/src/FormEditor.tsx`), a sessão é removida e o editor é desmontado. Lido no código; não exercitado no navegador.
- **Impacto:** a pessoa perde, sem confirmação, as alterações não salvas e as referências de conflito. Afeta o limite "nem descarta snapshots locais sem confirmação" e E01-REQ-59 no caso `401`.
- **Direção:** reautenticar sem desmontar o editor. Exige desenho próprio.

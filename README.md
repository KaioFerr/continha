# Continha

Um app simples para organizar despesas do dia a dia. Projeto feito como trabalho de faculdade, usando Kotlin e componentes tradicionais do Android.



https://github.com/user-attachments/assets/f3b8df3b-84dc-4ccd-9b1e-5faa41f35c9f



## O que dá para fazer

- Entrar com uma conta
- Adicionar despesas e categorias
- Filtrar lançamentos por categoria
- Ver um resumo dos gastos por categoria
- Manter os dados separados por usuário no Supabase

## Tecnologias

Kotlin, XML, RecyclerView, ViewModel, LiveData e Supabase (Auth, API e RLS).

## Abrir o projeto

Abra a pasta no Android Studio, aguarde a sincronização do Gradle e execute o app em um dispositivo Android.

O app precisa das propriedades `SUPABASE_URL` e `SUPABASE_ANON_KEY` no arquivo local `local.properties`. Use `local.properties.example` como modelo e preencha os valores do seu projeto Supabase. Esse arquivo local não deve ser commitado. A chave anon/publishable é pública; nunca use a chave `service_role` no aplicativo.

## Endpoints usados

As rotas abaixo usam a URL do projeto Supabase como base. Nas chamadas autenticadas, o app envia os headers `apikey` e `Authorization: Bearer <token>`. O JWT é recebido no login e o RLS limita os dados ao usuário autenticado.

| Método | Caminho | Para que serve |
| --- | --- | --- |
| POST | `/auth/v1/token?grant_type=password` | Faz login com e-mail e senha e retorna o token de acesso. |
| GET | `/rest/v1/lancamentos?select=*,categorias(nome)&order=created_at.desc` | Lista lançamentos com o nome da categoria, dos mais recentes para os mais antigos. |
| POST | `/rest/v1/lancamentos` | Cria um lançamento. Envia `descricao`, `valor` e, opcionalmente, `categoria_id`. |
| DELETE | `/rest/v1/lancamentos?id=eq.{id}` | Remove o lançamento com o ID informado. |
| GET | `/rest/v1/categorias?select=*&order=nome.asc` | Lista as categorias em ordem alfabética. |
| POST | `/rest/v1/categorias` | Cria uma categoria enviando `nome`. |

O relatório e o filtro são calculados no app a partir dos lançamentos e categorias recebidos; não usam endpoints separados.

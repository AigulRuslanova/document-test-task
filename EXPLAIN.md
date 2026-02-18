## Индексы.
Для ускорения поиска документов в таблицу document добавлены индексы по полям:
- number (так как api всегда использует поиск по этому полю)
- status (так как кроны ищут документы по этому полю)
В будущем возможно добавить индексы на поля createdAt, author, name, так как эти поля есть в фильтре в эндпойнте /search, 
но это будет зависеть от конкретных требований и объема данных.

В таблицу document_history добавлен индекс по полю document_id, так как при поиске документа с историей выполняется join по этому полю.

## Поисковые запросы.
В document сервисе есть всего 3 запроса для поиска документов:
# Поиск одного документа по номеру 
```bash
curl --location 'http://localhost:8080/api/v1/documents/DOC-0000000012'
```
В этом случае hibernate сгенерирует sql:
```sql
select d1_0.id,
       d1_0.author,
       d1_0.created_at,
       h1_0.document_id,
       h1_0.id,
       h1_0.action,
       h1_0.action_time,
       h1_0.comment,
       h1_0.initiator,
       d1_0.name,
       d1_0.number,
       d1_0.status,
       d1_0.updated_at,
       d1_0.version
from document d1_0
         left join document_history h1_0 on d1_0.id = h1_0.document_id
where d1_0.number='DOC-0000000012';
```
Explain этого запроса:
```
Nested Loop Left Join  (cost=0.57..16.99 rows=2 width=170)
  ->  Index Scan using idx_document_number on document d1_0  (cost=0.29..8.30 rows=1 width=93)
        Index Cond: ((number)::text = 'DOC-0000000012'::text)
  ->  Index Scan using idx_document_history_document_id on document_history h1_0  (cost=0.29..8.67 rows=2 width=77)
        Index Cond: (document_id = d1_0.id)
```

# Поиск документов по списку номеров
```bash
curl --location 'http://localhost:8080/api/v1/documents/by-numbers?sort=createdAt%2CDESC' \
--header 'Content-Type: application/json' \
--data '{
    "numbers": [
        "DOC-0000000016",
        "DOC-0000004000"
    ]
}'
```
В этом случае hibernate сгенерирует sql:
```sql
select d1_0.id,
       d1_0.author,
       d1_0.created_at,
       h1_0.document_id,
       h1_0.id,
       h1_0.action,
       h1_0.action_time,
       h1_0.comment,
       h1_0.initiator,
       d1_0.name,
       d1_0.number,
       d1_0.status,
       d1_0.updated_at,
       d1_0.version
from document d1_0
         left join document_history h1_0 on d1_0.id = h1_0.document_id
where d1_0.number in ('DOC-0000000016', 'DOC-0000004000')
order by d1_0.created_at desc
```
Explain этого запроса:
```
Sort  (cost=30.39..30.40 rows=4 width=170)
  Sort Key: d1_0.created_at DESC
  ->  Nested Loop Left Join  (cost=0.57..30.35 rows=4 width=170)
        ->  Index Scan using idx_document_number on document d1_0  (cost=0.29..12.97 rows=2 width=93)
"              Index Cond: ((number)::text = ANY ('{DOC-0000000016,DOC-0000004000}'::text[]))"
        ->  Index Scan using idx_document_history_document_id on document_history h1_0  (cost=0.29..8.67 rows=2 width=77)
              Index Cond: (document_id = d1_0.id)
```
## Поиск документов по фильтру
```bash
curl --location 'http://localhost:8080/api/v1/documents/search?sort=name%2CDESC' \
--header 'Content-Type: application/json' \
--data '{
    "period" : {
        "from" : "2026-02-18T11:07:29+00:00",
        "to" : "2026-02-18T11:08:29+00:00"
    },
    "author" : "John Doe"
}'
```
В этом случае hibernate сгенерирует sql:
```sql
select d1_0.id,
       d1_0.author,
       d1_0.created_at,
       h1_0.document_id,
       h1_0.id,
       h1_0.action,
       h1_0.action_time,
       h1_0.comment,
       h1_0.initiator,
       d1_0.name,
       d1_0.number,
       d1_0.status,
       d1_0.updated_at,
       d1_0.version
from document d1_0
         left join document_history h1_0 on d1_0.id = h1_0.document_id
where 1 = 1
  and d1_0.author='John Doe'
  and d1_0.created_at>='2026-02-18T11:07:29+00:00'
  and d1_0.created_at<='2026-02-18T11:08:29+00:00'
order by d1_0.name desc
```
Explain этого запроса:
```
Sort  (cost=521.20..521.21 rows=2 width=170)
  Sort Key: d1_0.name DESC
  ->  Nested Loop Left Join  (cost=0.29..521.19 rows=2 width=170)
        ->  Seq Scan on document d1_0  (cost=0.00..512.50 rows=1 width=93)
              Filter: ((created_at >= '2026-02-18 11:07:29+00'::timestamp with time zone) AND (created_at <= '2026-02-18 11:08:29+00'::timestamp with time zone) AND ((author)::text = 'John Doe'::text))
        ->  Index Scan using idx_document_history_document_id on document_history h1_0  (cost=0.29..8.67 rows=2 width=77)
              Index Cond: (document_id = d1_0.id)
```

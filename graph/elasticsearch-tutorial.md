# Comprehensive Elasticsearch Tutorial

A complete guide to understanding Elasticsearch internals, search mechanisms, and core concepts.

---

## Table of Contents

1. [What is Elasticsearch?](#1-what-is-elasticsearch)
2. [Architecture Overview](#2-architecture-overview)
3. [How Elasticsearch Works Internally](#3-how-elasticsearch-works-internally)
4. [Why Searching is Fast](#4-why-searching-is-fast)
5. [Mapping](#5-mapping)
6. [Analyzers and Tokenizers](#6-analyzers-and-tokenizers)
7. [Query DSL - Search Mechanisms](#7-query-dsl---search-mechanisms)
8. [Relevance Scoring (BM25)](#8-relevance-scoring-bm25)
9. [Aggregations](#9-aggregations)
10. [Best Practices](#10-best-practices)
11. [Quick Reference](#11-quick-reference)

---

## 1. What is Elasticsearch?

Elasticsearch is a **distributed, open-source search and analytics engine** built on top of Apache Lucene. It's designed to handle large volumes of data and provide **near real-time search** capabilities.

### Key Features

| Feature | Description |
|---------|-------------|
| **Full-Text Search** | Powerful text search with relevance scoring |
| **Distributed** | Scales horizontally across multiple nodes |
| **Near Real-Time** | Documents are searchable within ~1 second |
| **Schema-Free** | JSON documents, dynamic mapping |
| **RESTful API** | Simple HTTP/JSON interface |
| **Analytics** | Powerful aggregation framework |

### Common Use Cases

- **Log Analytics** (ELK Stack: Elasticsearch, Logstash, Kibana)
- **E-commerce Product Search**
- **Application Performance Monitoring (APM)**
- **Security Analytics (SIEM)**
- **Business Analytics**
- **Geospatial Data Analysis**

---

## 2. Architecture Overview

### Cluster Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        ELASTICSEARCH CLUSTER                     │
│                                                                   │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐          │
│  │   Node 1    │    │   Node 2    │    │   Node 3    │          │
│  │   (Master)  │    │   (Data)    │    │   (Data)    │          │
│  │             │    │             │    │             │          │
│  │ ┌─────────┐ │    │ ┌─────────┐ │    │ ┌─────────┐ │          │
│  │ │Shard P0 │ │    │ │Shard P1 │ │    │ │Shard P2 │ │          │
│  │ └─────────┘ │    │ └─────────┘ │    │ └─────────┘ │          │
│  │ ┌─────────┐ │    │ ┌─────────┐ │    │ ┌─────────┐ │          │
│  │ │Shard R1 │ │    │ │Shard R2 │ │    │ │Shard R0 │ │          │
│  │ └─────────┘ │    │ └─────────┘ │    │ └─────────┘ │          │
│  └─────────────┘    └─────────────┘    └─────────────┘          │
│                                                                   │
│  P = Primary Shard    R = Replica Shard                          │
└─────────────────────────────────────────────────────────────────┘
```

### Core Components

#### Cluster
A collection of nodes that together hold your entire data. Each cluster has a unique name.

#### Node
A single server that is part of the cluster. Node types include:
- **Master Node**: Manages cluster-wide settings and changes
- **Data Node**: Stores data and executes searches/aggregations
- **Coordinating Node**: Routes requests and reduces results
- **Ingest Node**: Pre-processes documents before indexing

#### Index
A collection of documents with similar characteristics (like a database in RDBMS).

#### Shard
A subdivision of an index. Each shard is a self-contained Lucene index.

```
┌──────────────────────────────────────────┐
│                  INDEX                    │
│  (e.g., "products")                       │
│                                          │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐  │
│  │ Shard 0  │ │ Shard 1  │ │ Shard 2  │  │
│  │          │ │          │ │          │  │
│  │ Doc 1    │ │ Doc 2    │ │ Doc 3    │  │
│  │ Doc 4    │ │ Doc 5    │ │ Doc 6    │  │
│  │ Doc 7    │ │ Doc 8    │ │ Doc 9    │  │
│  └──────────┘ └──────────┘ └──────────┘  │
└──────────────────────────────────────────┘
```

### Primary vs Replica Shards

| Aspect | Primary Shard | Replica Shard |
|--------|---------------|---------------|
| **Purpose** | Main entry for indexing | Redundancy & read scaling |
| **Count** | Fixed at index creation | Can be changed anytime |
| **Placement** | Any data node | Different node than primary |
| **Writes** | Handles all writes | Receives copies from primary |
| **Reads** | Can serve reads | Can serve reads |

---

## 3. How Elasticsearch Works Internally

### The Inverted Index

The **inverted index** is the core data structure that makes Elasticsearch fast. Instead of mapping documents to terms (forward index), it maps **terms to documents**.

#### Forward Index vs Inverted Index

```
FORWARD INDEX (Traditional)              INVERTED INDEX (Elasticsearch)
┌─────────┬──────────────────┐           ┌─────────────┬─────────────┐
│ Doc ID  │ Content          │           │ Term        │ Doc IDs     │
├─────────┼──────────────────┤           ├─────────────┼─────────────┤
│ 1       │ quick brown fox  │           │ brown       │ 1, 2        │
│ 2       │ brown dog        │           │ dog         │ 2, 3        │
│ 3       │ lazy dog         │           │ fox         │ 1           │
└─────────┴──────────────────┘           │ lazy        │ 3           │
                                         │ quick       │ 1           │
Search "brown" → Scan ALL docs           └─────────────┴─────────────┘
Time: O(n)
                                         Search "brown" → Direct lookup
                                         Time: O(1)
```

#### Building the Inverted Index

```
Original Document: "The Quick Brown Fox"
                        │
                        ▼
┌─────────────────────────────────────────┐
│           CHARACTER FILTERS              │
│   (Remove HTML, convert characters)      │
│   "The Quick Brown Fox"                  │
└─────────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────┐
│              TOKENIZER                   │
│   (Split into tokens)                    │
│   ["The", "Quick", "Brown", "Fox"]       │
└─────────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────┐
│            TOKEN FILTERS                 │
│   (Lowercase, stemming, stop words)      │
│   ["quick", "brown", "fox"]              │
└─────────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────┐
│           INVERTED INDEX                 │
│   brown → [doc1]                         │
│   fox   → [doc1]                         │
│   quick → [doc1]                         │
└─────────────────────────────────────────┘
```

### Segments Architecture

Data in Elasticsearch is stored in **immutable segments**. Each shard contains multiple segments.

```
┌─────────────────────────────────────────────────┐
│                    SHARD                         │
│                                                  │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐       │
│  │Segment 0 │  │Segment 1 │  │Segment 2 │       │
│  │          │  │          │  │          │       │
│  │ Inverted │  │ Inverted │  │ Inverted │       │
│  │  Index   │  │  Index   │  │  Index   │       │
│  │          │  │          │  │          │       │
│  │Doc Values│  │Doc Values│  │Doc Values│       │
│  │          │  │          │  │          │       │
│  │ Stored   │  │ Stored   │  │ Stored   │       │
│  │ Fields   │  │ Fields   │  │ Fields   │       │
│  └──────────┘  └──────────┘  └──────────┘       │
│                                                  │
│         ┌──────────────────────┐                │
│         │   COMMIT POINT       │                │
│         │ (List of segments)   │                │
│         └──────────────────────┘                │
└─────────────────────────────────────────────────┘
```

#### Segment Lifecycle

1. **New documents** → Written to in-memory buffer
2. **Refresh** (every 1s) → Buffer flushed to new segment (searchable)
3. **Flush** → Segments written to disk
4. **Merge** → Small segments merged into larger ones

```
Time ──────────────────────────────────────────────────►

  Buffer    Refresh     New         Merge
    │         │       Segment        │
    ▼         ▼         ▼            ▼
┌──────┐   ┌─────┐   ┌─────┐    ┌─────────┐
│ Doc1 │──►│Seg 0│   │Seg 1│───►│         │
│ Doc2 │   └─────┘   └─────┘    │  Merged │
│ Doc3 │   ┌─────┐   ┌─────┐───►│  Segment│
└──────┘   │Seg 2│   │Seg 3│    │         │
           └─────┘   └─────┘    └─────────┘
```

### Why Segments are Immutable

| Benefit | Explanation |
|---------|-------------|
| **No Locking** | No concurrent write conflicts |
| **Caching** | Segments can be cached efficiently |
| **Compression** | Better compression ratios |
| **Consistency** | No partial writes |

**Deletions**: Documents are marked as deleted in a `.del` file; they're removed during segment merges.

---

## 4. Why Searching is Fast

### Key Reasons for Speed

#### 1. Inverted Index - O(1) Lookup
```
Traditional Database: Scan all rows → O(n)
Elasticsearch:        Hash lookup   → O(1)
```

#### 2. Distributed Search (Scatter-Gather)

```
                    ┌─────────────┐
                    │ Coordinator │
                    │    Node     │
                    └──────┬──────┘
           ┌───────────────┼───────────────┐
           ▼               ▼               ▼
      ┌─────────┐     ┌─────────┐     ┌─────────┐
      │ Shard 0 │     │ Shard 1 │     │ Shard 2 │
      │ Search  │     │ Search  │     │ Search  │
      └────┬────┘     └────┬────┘     └────┬────┘
           │               │               │
           └───────────────┼───────────────┘
                           ▼
                    ┌─────────────┐
                    │   Merge &   │
                    │   Return    │
                    └─────────────┘

All shards searched in PARALLEL
```

#### 3. Doc Values for Aggregations

Doc Values are columnar storage optimized for sorting and aggregations:

```
ROW-ORIENTED (Inverted Index)     COLUMN-ORIENTED (Doc Values)
┌─────┬───────┬───────┐           ┌─────┬─────┬─────┐
│ Doc │ Price │ Brand │           │Doc 1│Doc 2│Doc 3│
├─────┼───────┼───────┤           ├─────┼─────┼─────┤
│  1  │  100  │ Nike  │   Price   │ 100 │ 200 │ 150 │
│  2  │  200  │ Adidas│           └─────┴─────┴─────┘
│  3  │  150  │ Nike  │           ┌─────┬─────┬─────┐
└─────┴───────┴───────┘   Brand   │Nike │Adid │Nike │
                                  └─────┴─────┴─────┘

Aggregation on Price:             Sequential read of Price column
Read all rows, extract Price      Much faster!
```

#### 4. Caching

| Cache Type | What it Caches |
|------------|----------------|
| **Node Query Cache** | Filter query results |
| **Shard Request Cache** | Aggregation results |
| **Field Data Cache** | Field values for sorting |

#### 5. Skip Lists and Compression

- **Skip Lists**: Fast navigation within posting lists
- **Frame of Reference (FOR)**: Delta encoding for doc IDs
- **Roaring Bitmaps**: Efficient set operations

---

## 5. Mapping

Mapping defines how documents and their fields are stored and indexed.

### Dynamic vs Explicit Mapping

```
┌──────────────────────────────────────────────────────────────┐
│                    MAPPING STRATEGIES                         │
├──────────────────────────┬───────────────────────────────────┤
│     DYNAMIC MAPPING      │        EXPLICIT MAPPING           │
├──────────────────────────┼───────────────────────────────────┤
│ • Auto-detects types     │ • Pre-defined schema              │
│ • Good for prototyping   │ • Production recommended          │
│ • Flexible               │ • Full control                    │
│ • May create wrong types │ • Prevents mapping issues         │
└──────────────────────────┴───────────────────────────────────┘
```

### Field Data Types

#### Core Types

| Type | Description | Example |
|------|-------------|---------|
| `text` | Full-text searchable, analyzed | Product descriptions |
| `keyword` | Exact values, not analyzed | Status codes, IDs |
| `long`, `integer`, `short`, `byte` | Numeric integers | Quantity, age |
| `double`, `float` | Floating point | Price, rating |
| `boolean` | true/false | is_active |
| `date` | Date/time | created_at |
| `object` | JSON object | Nested data |
| `nested` | Array of objects (independent) | Comments, tags |

#### Explicit Mapping Example

```json
PUT /products
{
  "mappings": {
    "properties": {
      "name": {
        "type": "text",
        "analyzer": "standard",
        "fields": {
          "keyword": {
            "type": "keyword"
          }
        }
      },
      "price": {
        "type": "float"
      },
      "category": {
        "type": "keyword"
      },
      "description": {
        "type": "text",
        "analyzer": "english"
      },
      "created_at": {
        "type": "date",
        "format": "yyyy-MM-dd HH:mm:ss||epoch_millis"
      },
      "in_stock": {
        "type": "boolean"
      },
      "tags": {
        "type": "keyword"
      },
      "metadata": {
        "type": "object",
        "enabled": false
      }
    }
  }
}
```

### Multi-Fields

Store the same field in different ways:

```json
"title": {
  "type": "text",           // For full-text search
  "fields": {
    "keyword": {
      "type": "keyword"     // For exact match & aggregations
    },
    "autocomplete": {
      "type": "text",
      "analyzer": "autocomplete"  // For suggestions
    }
  }
}
```

### Dynamic Mapping Rules

| JSON Type | Elasticsearch Type |
|-----------|-------------------|
| `null` | No field added |
| `true` / `false` | `boolean` |
| `123` | `long` |
| `123.45` | `float` |
| `"2024-01-15"` | `date` (if matches format) |
| `"hello world"` | `text` + `keyword` subfield |
| `{ ... }` | `object` |
| `[ ... ]` | Depends on first element |

### Mapping Parameters

| Parameter | Description |
|-----------|-------------|
| `index` | Whether field is searchable (default: true) |
| `store` | Store field separately (default: false) |
| `doc_values` | Enable doc values (default: true for most) |
| `norms` | Store normalization factors (default: true for text) |
| `copy_to` | Copy field values to another field |
| `null_value` | Substitute for null values |
| `coerce` | Try to convert strings to numbers |

---

## 6. Analyzers and Tokenizers

### Anatomy of an Analyzer

```
┌──────────────────────────────────────────────────────────────────┐
│                         ANALYZER                                  │
│                                                                   │
│   Input: "The <b>QUICK</b> brown fox's ears"                     │
│                          │                                        │
│                          ▼                                        │
│   ┌────────────────────────────────────────┐                     │
│   │        CHARACTER FILTERS               │                     │
│   │   (0 or more, applied in order)        │                     │
│   │                                        │                     │
│   │   • html_strip → removes HTML tags     │                     │
│   │   • mapping → character substitution   │                     │
│   │   • pattern_replace → regex replace    │                     │
│   │                                        │                     │
│   │   Output: "The QUICK brown fox's ears" │                     │
│   └────────────────────────────────────────┘                     │
│                          │                                        │
│                          ▼                                        │
│   ┌────────────────────────────────────────┐                     │
│   │           TOKENIZER                    │                     │
│   │   (exactly 1, creates tokens)          │                     │
│   │                                        │                     │
│   │   • standard → word boundaries         │                     │
│   │   • whitespace → split on whitespace   │                     │
│   │   • ngram → character n-grams          │                     │
│   │   • edge_ngram → prefix n-grams        │                     │
│   │                                        │                     │
│   │   Output: [The, QUICK, brown, fox's, ears] │                 │
│   └────────────────────────────────────────┘                     │
│                          │                                        │
│                          ▼                                        │
│   ┌────────────────────────────────────────┐                     │
│   │          TOKEN FILTERS                 │                     │
│   │   (0 or more, applied in order)        │                     │
│   │                                        │                     │
│   │   • lowercase → lowercases tokens      │                     │
│   │   • stop → removes stop words          │                     │
│   │   • stemmer → reduces to root form     │                     │
│   │   • synonym → adds synonyms            │                     │
│   │   • asciifolding → removes accents     │                     │
│   │                                        │                     │
│   │   Output: [quick, brown, fox, ear]     │                     │
│   └────────────────────────────────────────┘                     │
│                          │                                        │
│                          ▼                                        │
│   Final Tokens: [quick, brown, fox, ear]                         │
└──────────────────────────────────────────────────────────────────┘
```

### Built-in Analyzers

| Analyzer | Description | Example Input → Output |
|----------|-------------|------------------------|
| `standard` | Default, good for most languages | "The Quick-Fox" → [the, quick, fox] |
| `simple` | Splits on non-letters, lowercases | "The Quick-Fox" → [the, quick, fox] |
| `whitespace` | Splits on whitespace only | "The Quick-Fox" → [The, Quick-Fox] |
| `stop` | Like simple + removes stop words | "The Quick Fox" → [quick, fox] |
| `keyword` | No tokenization (entire string) | "New York" → [New York] |
| `pattern` | Regex-based tokenization | Configurable |
| `language` | Language-specific (english, french, etc.) | Stemming, stop words |

### Common Tokenizers

| Tokenizer | Behavior | Example |
|-----------|----------|---------|
| `standard` | Word boundary rules | "quick-fox" → [quick, fox] |
| `letter` | Non-letter characters | "2quick2fox" → [quick, fox] |
| `whitespace` | Whitespace only | "quick fox" → [quick, fox] |
| `ngram` | Character n-grams | "fox" (2-3) → [fo, fox, ox] |
| `edge_ngram` | Edge n-grams | "fox" (1-3) → [f, fo, fox] |
| `path_hierarchy` | Path tokenization | "/a/b/c" → [/a, /a/b, /a/b/c] |

### Common Token Filters

| Filter | Purpose | Example |
|--------|---------|---------|
| `lowercase` | Lowercase all tokens | "FOX" → "fox" |
| `uppercase` | Uppercase all tokens | "fox" → "FOX" |
| `stop` | Remove stop words | "the fox" → "fox" |
| `stemmer` | Reduce to stem | "running" → "run" |
| `snowball` | Language-aware stemmer | "foxes" → "fox" |
| `synonym` | Add synonyms | "quick" → "quick", "fast" |
| `asciifolding` | Remove accents | "café" → "cafe" |
| `trim` | Remove whitespace | " fox " → "fox" |
| `unique` | Remove duplicate tokens | [a, b, a] → [a, b] |

### Custom Analyzer Example

```json
PUT /my_index
{
  "settings": {
    "analysis": {
      "char_filter": {
        "my_char_filter": {
          "type": "mapping",
          "mappings": ["& => and", "| => or"]
        }
      },
      "tokenizer": {
        "my_tokenizer": {
          "type": "edge_ngram",
          "min_gram": 2,
          "max_gram": 10,
          "token_chars": ["letter", "digit"]
        }
      },
      "filter": {
        "my_synonym_filter": {
          "type": "synonym",
          "synonyms": ["quick,fast,speedy"]
        }
      },
      "analyzer": {
        "my_custom_analyzer": {
          "type": "custom",
          "char_filter": ["html_strip", "my_char_filter"],
          "tokenizer": "my_tokenizer",
          "filter": ["lowercase", "my_synonym_filter", "asciifolding"]
        }
      }
    }
  },
  "mappings": {
    "properties": {
      "title": {
        "type": "text",
        "analyzer": "my_custom_analyzer"
      }
    }
  }
}
```

### Testing Analyzers

```json
// Test built-in analyzer
POST /_analyze
{
  "analyzer": "standard",
  "text": "The Quick Brown Fox!"
}

// Test custom analyzer
POST /my_index/_analyze
{
  "analyzer": "my_custom_analyzer",
  "text": "The Quick Brown Fox!"
}

// Test with explicit components
POST /_analyze
{
  "tokenizer": "standard",
  "filter": ["lowercase", "stop"],
  "text": "The Quick Brown Fox!"
}
```

---

## 7. Query DSL - Search Mechanisms

### Query vs Filter Context

```
┌─────────────────────────────────────────────────────────────┐
│                    QUERY CONTEXT                             │
│  • "How well does this document match?"                      │
│  • Calculates relevance score (_score)                       │
│  • Used in: query parameter of bool query                    │
│  • Examples: match, multi_match, query_string                │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    FILTER CONTEXT                            │
│  • "Does this document match? Yes/No"                        │
│  • No scoring (score = 0 or constant)                        │
│  • Cached for performance                                    │
│  • Used in: filter, must_not of bool query                   │
│  • Examples: term, range, exists                             │
└─────────────────────────────────────────────────────────────┘
```

### Full-Text vs Term-Level Queries

```
┌──────────────────────────────────────────────────────────────┐
│              FULL-TEXT QUERIES                                │
│                                                               │
│  • Query string IS analyzed                                   │
│  • Used for: text fields, natural language search             │
│  • Types: match, multi_match, match_phrase, query_string      │
│                                                               │
│  Search: "Running Shoes"                                      │
│      ↓ (analyzed)                                             │
│  Tokens: [running, shoes] or [run, shoe] (with stemming)      │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│              TERM-LEVEL QUERIES                               │
│                                                               │
│  • Query string is NOT analyzed                               │
│  • Used for: keyword fields, exact values                     │
│  • Types: term, terms, range, exists, prefix, wildcard        │
│                                                               │
│  Search: "ACTIVE"                                             │
│      ↓ (not analyzed)                                         │
│  Exact match: "ACTIVE" (won't match "active")                 │
└──────────────────────────────────────────────────────────────┘
```

### Common Query Types

#### Match Query (Full-Text)

```json
// Basic match
GET /products/_search
{
  "query": {
    "match": {
      "description": "comfortable running shoes"
    }
  }
}

// Match with options
GET /products/_search
{
  "query": {
    "match": {
      "description": {
        "query": "comfortable running shoes",
        "operator": "and",           // all terms must match
        "fuzziness": "AUTO",         // typo tolerance
        "minimum_should_match": "75%" // % of terms that must match
      }
    }
  }
}
```

#### Match Phrase Query

```json
// Terms must appear in order, adjacent
GET /products/_search
{
  "query": {
    "match_phrase": {
      "description": {
        "query": "running shoes",
        "slop": 1    // allow 1 word between terms
      }
    }
  }
}
```

#### Multi-Match Query

```json
GET /products/_search
{
  "query": {
    "multi_match": {
      "query": "nike running",
      "fields": ["name^3", "description", "brand^2"],  // ^ = boost
      "type": "best_fields",    // or: most_fields, cross_fields, phrase
      "tie_breaker": 0.3
    }
  }
}
```

#### Term Query (Exact Match)

```json
GET /products/_search
{
  "query": {
    "term": {
      "status": {
        "value": "published"
      }
    }
  }
}

// Multiple exact values
GET /products/_search
{
  "query": {
    "terms": {
      "category": ["shoes", "boots", "sandals"]
    }
  }
}
```

#### Range Query

```json
GET /products/_search
{
  "query": {
    "range": {
      "price": {
        "gte": 50,      // greater than or equal
        "lte": 200,     // less than or equal
        "boost": 2.0
      }
    }
  }
}

// Date range
GET /logs/_search
{
  "query": {
    "range": {
      "timestamp": {
        "gte": "now-7d/d",    // 7 days ago, rounded to day
        "lt": "now/d"
      }
    }
  }
}
```

### Bool Query (Compound Query)

The bool query combines multiple queries with boolean logic:

```
┌──────────────────────────────────────────────────────────────┐
│                      BOOL QUERY                               │
│                                                               │
│  ┌──────────┐                                                 │
│  │   must   │  AND - All clauses must match                   │
│  │          │       Contributes to score                      │
│  └──────────┘                                                 │
│                                                               │
│  ┌──────────┐                                                 │
│  │  should  │  OR  - At least one should match                │
│  │          │       (or uses minimum_should_match)            │
│  │          │       Contributes to score                      │
│  └──────────┘                                                 │
│                                                               │
│  ┌──────────┐                                                 │
│  │  filter  │  AND - Must match, but no scoring               │
│  │          │       Results are cached                        │
│  └──────────┘                                                 │
│                                                               │
│  ┌──────────┐                                                 │
│  │ must_not │  NOT - Must not match                           │
│  │          │       No scoring, results cached                │
│  └──────────┘                                                 │
└──────────────────────────────────────────────────────────────┘
```

#### Bool Query Example

```json
GET /products/_search
{
  "query": {
    "bool": {
      "must": [
        { "match": { "name": "running shoes" } }
      ],
      "should": [
        { "term": { "brand": "nike" } },
        { "term": { "brand": "adidas" } }
      ],
      "filter": [
        { "range": { "price": { "lte": 150 } } },
        { "term": { "in_stock": true } }
      ],
      "must_not": [
        { "term": { "status": "discontinued" } }
      ],
      "minimum_should_match": 1
    }
  }
}
```

### Other Useful Queries

```json
// Exists - field has a value
{ "exists": { "field": "description" } }

// Prefix - starts with
{ "prefix": { "name.keyword": "nike" } }

// Wildcard - pattern matching
{ "wildcard": { "name.keyword": "ni*e" } }

// Regexp - regular expression
{ "regexp": { "name.keyword": "ni.+e" } }

// Fuzzy - typo tolerance
{ "fuzzy": { "name": { "value": "niike", "fuzziness": "AUTO" } } }

// IDs - match by document IDs
{ "ids": { "values": ["1", "2", "3"] } }
```

---

## 8. Relevance Scoring (BM25)

### How Scoring Works

Elasticsearch uses **BM25** (Best Matching 25) as the default scoring algorithm. It evolved from TF-IDF.

```
┌──────────────────────────────────────────────────────────────┐
│                    BM25 SCORING                               │
│                                                               │
│  Score = IDF × TF_saturated × Field_Length_Norm               │
│                                                               │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │ IDF (Inverse Document Frequency)                        │ │
│  │                                                          │ │
│  │ • Rare terms = Higher score                              │ │
│  │ • Common terms = Lower score                             │ │
│  │                                                          │ │
│  │ log(1 + (N - n + 0.5) / (n + 0.5))                      │ │
│  │   N = total documents                                    │ │
│  │   n = documents containing term                          │ │
│  └─────────────────────────────────────────────────────────┘ │
│                                                               │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │ TF (Term Frequency) with Saturation                     │ │
│  │                                                          │ │
│  │ • More occurrences = Higher score (with diminishing     │ │
│  │   returns)                                               │ │
│  │ • Prevents very long documents from dominating          │ │
│  │                                                          │ │
│  │ (tf × (k1 + 1)) / (tf + k1 × (1 - b + b × L))          │ │
│  │   k1 = saturation parameter (default: 1.2)              │ │
│  │   b  = length normalization (default: 0.75)             │ │
│  │   L  = field length / avg field length                  │ │
│  └─────────────────────────────────────────────────────────┘ │
│                                                               │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │ Field Length Normalization                              │ │
│  │                                                          │ │
│  │ • Shorter fields = Higher score                          │ │
│  │ • Match in title vs. match in body                       │ │
│  └─────────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────┘
```

### TF-IDF vs BM25

| Aspect | TF-IDF | BM25 |
|--------|--------|------|
| Term Frequency | Linear growth | Saturates (diminishing returns) |
| Length Norm | Global | Configurable (b parameter) |
| Default in ES | Before v5.0 | v5.0 and later |

### Understanding Scores with Explain API

```json
GET /products/_explain/1
{
  "query": {
    "match": {
      "description": "running shoes"
    }
  }
}

// Response shows breakdown:
{
  "explanation": {
    "value": 2.876,
    "description": "sum of:",
    "details": [
      {
        "value": 1.456,
        "description": "weight(description:running)",
        "details": [
          { "value": 0.693, "description": "idf" },
          { "value": 2.1, "description": "tf" }
        ]
      },
      {
        "value": 1.42,
        "description": "weight(description:shoes)"
      }
    ]
  }
}
```

### Boosting

```json
// Field-level boost
GET /products/_search
{
  "query": {
    "multi_match": {
      "query": "nike running",
      "fields": [
        "name^3",        // 3x importance
        "description",   // 1x (default)
        "tags^0.5"       // 0.5x importance
      ]
    }
  }
}

// Query-level boost
GET /products/_search
{
  "query": {
    "bool": {
      "should": [
        {
          "match": {
            "brand": {
              "query": "nike",
              "boost": 2
            }
          }
        }
      ]
    }
  }
}
```

---

## 9. Aggregations

Aggregations provide analytics capabilities: grouping, metrics, and statistics.

### Aggregation Types

```
┌──────────────────────────────────────────────────────────────┐
│                   AGGREGATION TYPES                           │
│                                                               │
│  ┌────────────────────────────────────────────────────────┐  │
│  │ BUCKET AGGREGATIONS                                     │  │
│  │ Group documents into buckets                            │  │
│  │                                                         │  │
│  │ • terms - by field value                                │  │
│  │ • range - by numeric ranges                             │  │
│  │ • date_histogram - by time intervals                    │  │
│  │ • histogram - by numeric intervals                      │  │
│  │ • filters - by query conditions                         │  │
│  │ • nested - for nested documents                         │  │
│  │ • geo_distance - by distance from point                 │  │
│  └────────────────────────────────────────────────────────┘  │
│                                                               │
│  ┌────────────────────────────────────────────────────────┐  │
│  │ METRIC AGGREGATIONS                                     │  │
│  │ Calculate values from fields                            │  │
│  │                                                         │  │
│  │ • avg, sum, min, max                                    │  │
│  │ • stats (all basic stats)                               │  │
│  │ • extended_stats (variance, std_dev)                    │  │
│  │ • cardinality (unique count)                            │  │
│  │ • percentiles, percentile_ranks                         │  │
│  │ • value_count                                           │  │
│  │ • top_hits (top matching documents)                     │  │
│  └────────────────────────────────────────────────────────┘  │
│                                                               │
│  ┌────────────────────────────────────────────────────────┐  │
│  │ PIPELINE AGGREGATIONS                                   │  │
│  │ Aggregate on other aggregation results                  │  │
│  │                                                         │  │
│  │ • avg_bucket, sum_bucket, min_bucket, max_bucket        │  │
│  │ • derivative - rate of change                           │  │
│  │ • cumulative_sum                                        │  │
│  │ • moving_avg - smoothing                                │  │
│  │ • bucket_script - custom calculations                   │  │
│  │ • bucket_sort - sort buckets                            │  │
│  └────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
```

### Bucket Aggregations

#### Terms Aggregation

```json
// Group by category
GET /products/_search
{
  "size": 0,
  "aggs": {
    "categories": {
      "terms": {
        "field": "category.keyword",
        "size": 10,
        "order": { "_count": "desc" }
      }
    }
  }
}

// Response
{
  "aggregations": {
    "categories": {
      "buckets": [
        { "key": "electronics", "doc_count": 1500 },
        { "key": "clothing", "doc_count": 1200 },
        { "key": "books", "doc_count": 800 }
      ]
    }
  }
}
```

#### Date Histogram

```json
// Orders by month
GET /orders/_search
{
  "size": 0,
  "aggs": {
    "orders_over_time": {
      "date_histogram": {
        "field": "order_date",
        "calendar_interval": "month",
        "format": "yyyy-MM"
      }
    }
  }
}
```

#### Range Aggregation

```json
// Products by price range
GET /products/_search
{
  "size": 0,
  "aggs": {
    "price_ranges": {
      "range": {
        "field": "price",
        "ranges": [
          { "key": "cheap", "to": 50 },
          { "key": "moderate", "from": 50, "to": 150 },
          { "key": "expensive", "from": 150 }
        ]
      }
    }
  }
}
```

### Metric Aggregations

```json
GET /products/_search
{
  "size": 0,
  "aggs": {
    "avg_price": { "avg": { "field": "price" } },
    "max_price": { "max": { "field": "price" } },
    "min_price": { "min": { "field": "price" } },
    "total_revenue": { "sum": { "field": "revenue" } },
    "price_stats": { "stats": { "field": "price" } },
    "unique_brands": { "cardinality": { "field": "brand.keyword" } },
    "price_percentiles": {
      "percentiles": {
        "field": "price",
        "percents": [25, 50, 75, 95, 99]
      }
    }
  }
}
```

### Nested Aggregations

```json
// Average price per category
GET /products/_search
{
  "size": 0,
  "aggs": {
    "by_category": {
      "terms": {
        "field": "category.keyword",
        "size": 10
      },
      "aggs": {
        "avg_price": {
          "avg": { "field": "price" }
        },
        "price_stats": {
          "stats": { "field": "price" }
        }
      }
    }
  }
}
```

### Multi-Level Nesting

```json
// Sales by category, then by month
GET /sales/_search
{
  "size": 0,
  "aggs": {
    "by_category": {
      "terms": { "field": "category.keyword" },
      "aggs": {
        "by_month": {
          "date_histogram": {
            "field": "date",
            "calendar_interval": "month"
          },
          "aggs": {
            "total_sales": { "sum": { "field": "amount" } },
            "avg_sale": { "avg": { "field": "amount" } }
          }
        }
      }
    }
  }
}
```

### Pipeline Aggregations

```json
// Find the month with maximum sales
GET /sales/_search
{
  "size": 0,
  "aggs": {
    "sales_per_month": {
      "date_histogram": {
        "field": "date",
        "calendar_interval": "month"
      },
      "aggs": {
        "total_sales": { "sum": { "field": "amount" } }
      }
    },
    "max_monthly_sales": {
      "max_bucket": {
        "buckets_path": "sales_per_month>total_sales"
      }
    },
    "avg_monthly_sales": {
      "avg_bucket": {
        "buckets_path": "sales_per_month>total_sales"
      }
    }
  }
}

// Cumulative sum
GET /sales/_search
{
  "size": 0,
  "aggs": {
    "sales_per_month": {
      "date_histogram": {
        "field": "date",
        "calendar_interval": "month"
      },
      "aggs": {
        "monthly_total": { "sum": { "field": "amount" } },
        "cumulative_sales": {
          "cumulative_sum": {
            "buckets_path": "monthly_total"
          }
        }
      }
    }
  }
}
```

### Filter + Aggregation

```json
// Aggregate only on filtered results
GET /products/_search
{
  "size": 0,
  "query": {
    "bool": {
      "filter": [
        { "term": { "status": "active" } },
        { "range": { "price": { "gte": 10 } } }
      ]
    }
  },
  "aggs": {
    "categories": {
      "terms": { "field": "category.keyword" }
    }
  }
}
```

---

## 10. Best Practices

### Index Design

| Practice | Description |
|----------|-------------|
| **Use explicit mappings** | Define mappings before indexing in production |
| **Choose right shard count** | ~20-40GB per shard, consider query parallelism |
| **Use aliases** | Abstract index names for zero-downtime reindexing |
| **Disable unused features** | Set `index: false` for non-searchable fields |
| **Use keyword for exact match** | Don't analyze fields used for filtering/aggregations |

### Query Optimization

| Practice | Description |
|----------|-------------|
| **Use filter context** | For yes/no conditions (cacheable) |
| **Avoid wildcard prefix** | `*foo` is very slow |
| **Limit result size** | Use pagination, avoid deep pagination |
| **Use source filtering** | Return only needed fields |
| **Prefer term over match** | For keyword fields |

### Scaling

| Practice | Description |
|----------|-------------|
| **Use replicas for read scaling** | More replicas = more read throughput |
| **Hot-warm-cold architecture** | Move old data to cheaper storage |
| **Index lifecycle management** | Automate rollover, shrink, delete |
| **Use bulk API** | Batch indexing operations |

### Monitoring

```json
// Cluster health
GET /_cluster/health

// Node stats
GET /_nodes/stats

// Index stats
GET /my_index/_stats

// Slow log (in elasticsearch.yml)
index.search.slowlog.threshold.query.warn: 10s
index.indexing.slowlog.threshold.index.warn: 10s
```

---

## 11. Quick Reference

### Common API Endpoints

| Operation | Endpoint |
|-----------|----------|
| Create index | `PUT /index_name` |
| Delete index | `DELETE /index_name` |
| Index document | `POST /index/_doc` |
| Get document | `GET /index/_doc/id` |
| Update document | `POST /index/_update/id` |
| Delete document | `DELETE /index/_doc/id` |
| Search | `GET /index/_search` |
| Bulk operations | `POST /_bulk` |
| Get mapping | `GET /index/_mapping` |
| Analyze text | `POST /_analyze` |
| Refresh index | `POST /index/_refresh` |
| Reindex | `POST /_reindex` |

### Query Cheat Sheet

```json
// Match all
{ "match_all": {} }

// Full-text search
{ "match": { "field": "text" } }

// Exact match
{ "term": { "field": "value" } }

// Range
{ "range": { "field": { "gte": 10, "lte": 20 } } }

// Boolean
{ "bool": { "must": [], "should": [], "filter": [], "must_not": [] } }

// Exists
{ "exists": { "field": "field_name" } }

// Wildcard
{ "wildcard": { "field": "*pattern*" } }

// Nested
{ "nested": { "path": "obj", "query": { ... } } }
```

### Aggregation Cheat Sheet

```json
// Terms (group by)
{ "terms": { "field": "category.keyword" } }

// Date histogram
{ "date_histogram": { "field": "date", "calendar_interval": "day" } }

// Stats
{ "stats": { "field": "price" } }

// Cardinality (unique count)
{ "cardinality": { "field": "user_id" } }

// Top hits
{ "top_hits": { "size": 3, "sort": [{ "date": "desc" }] } }
```

---

## Sources and Further Reading

- [Elasticsearch from the Bottom Up](https://www.elastic.co/blog/found-elasticsearch-from-the-bottom-up)
- [Elasticsearch Inverted Index](https://codingexplained.com/coding/elasticsearch/understanding-the-inverted-index-in-elasticsearch)
- [Boolean Query Reference](https://www.elastic.co/docs/reference/query-languages/query-dsl/query-dsl-bool-query)
- [Aggregations Guide](https://www.elastic.co/guide/en/elasticsearch/reference/current/search-aggregations.html)
- [Mapping Documentation](https://www.elastic.co/guide/en/elasticsearch/reference/current/mapping.html)
- [Analyzer Anatomy](https://www.elastic.co/guide/en/elasticsearch/reference/current/analyzer-anatomy.html)
- [BM25 Algorithm](https://www.elastic.co/blog/practical-bm25-part-2-the-bm25-algorithm-and-its-variables)
- [Clusters, Nodes, and Shards](https://www.elastic.co/docs/deploy-manage/distributed-architecture/clusters-nodes-shards)
- [Elasticsearch Scoring and Explain API](https://www.elastic.co/search-labs/blog/elasticsearch-scoring-and-explain-api)
- [Pipeline Aggregations](https://www.elastic.co/guide/en/elasticsearch/reference/current/search-aggregations-pipeline.html)

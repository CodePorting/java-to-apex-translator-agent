# 2.  How Does the Java to apex translator work?

The main process consists of several key stages:

## 1. Preprocessing  
Since Apex does not support namespaces, we have to **resolve type name conflicts**.

The translator performs the following actions:
- Builds an Abstract Syntax Tree (AST) with a semantic model and type resolver
- Traverses all `classOrInterfaceDeclaration` nodes
- Upon detecting types with identical names, renames them to the format:  
  **`package_name_className`**
- Replaces types accordingly in all usage contexts:
  - Variable declarations
  - Method argument declarations
  - Method return types

## 2. AI Translation

Two types of LLM APIs are supported:
- **OpenAI Chat GPT**
- **DeepSeek-r1**

### Tested Models

| Model | Test Results |
|-------|--------------|
| `gpt-4o-mini` | Most complete and stable results |
| `gpt-3.5-turbo` | Frequent errors, ignores requirements with large volumes |
| `gpt-3.5-turbo-16k` | Refuses to translate long files |
| `deepseek-r1:14b` | Unstable results (limited distilled model) |

**Main difference between APIs** — response format.

## 3. Postprocessing

Using regular expressions, the translator fixes common errors after AI translation:

- Removal of leftover imports and package names
- Replacement of double quotes with single quotes

### Verification and Correction Cycle
After postprocessing:
1. The translator sends the Apex project to Salesforce for verification
2. Receives a list of compilation errors
3. Depending on the value of `config.maxRetryCount`, performs N cycles:
   - Sending requests to AI to resolve compilation errors
   - Re-verifying the code in Salesforce

 **Recommendation:**  
Do not set a high value for `config.maxRetryCount` because:
- Processing requests takes significant time
- Results may not improve substantially

## 4. Project Scaffolding

The translator:
1. Creates the Apex project structure using the Salesforce CLI utility
2. Serializes translated types into the folder:
force-app/main/default/classes

## 5. Manual Correction

Most likely, after translation the Apex project will contain some syntax errors, so **final manual adjustment** will be required using:

- Visual Studio Code
- IntelliJ IDEA
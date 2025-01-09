# 3. Setting Up the Environment

## 1. Create a Salesforce Account (Developer Organization)

**Registration Link:**  
[https://developer.salesforce.com/signup](https://developer.salesforce.com/signup)

 Some countries are **not eligible** for Salesforce, if your country is restricted, select another country in the sign-up form

After registration you will receive your organization's unique URL. Examples:
- `https://aspose-dev-ed.develop.my.salesforce.com`
- `https://aspose-dev-ed.develop.lightning.force.com`

 **Save** this URL for accessing your organization  
 In all following instructions, **replace** `https://aspose-dev-ed.develop.my.salesforce.com` with your actual organization URL

## 2. Obtain Access to LLM API

If connecting to external api like `api.openai.com`, you will need an `apiKey`, which can be requested from your manager.  
   If you are connecting to LLM instances deployed within the company, an `apiKey` is not required.


## 3. Install Salesforce CLI

**Download Link:**  
[https://developer.salesforce.com/tools/salesforcecli](https://developer.salesforce.com/tools/salesforcecli)

### Windows Configuration
Add to environment variable `PATH`:  
`C:\your_installation_path\Salesforce\sfcli\bin`

## 4. Install IDE Extensions

| IDE | Extension | Cost |
|-----|-----------|------|
| **Visual Studio Code** | Salesforce Extension Pack | Free |
| **IntelliJ IDEA** | [Illuminated Cloud](https://www.illuminatedcloud.com/) | Paid |
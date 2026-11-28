package com.meranoli.beta;
public final class AccountDeletionApiCheck {
 static void ok(boolean x){if(!x)throw new AssertionError();}
 static void fail(AccountDeletionApi api,String code)throws Exception{try{api.begin("valid_token_example");throw new AssertionError();}catch(AccountDeletionApi.Failure e){ok(code.equals(e.code));}}
 public static void main(String[] args)throws Exception{
  new AccountDeletionApi(t->new AccountDeletionApi.WireResult(200,"application/json","{\"status\":\"profile_data_deleted\"}")).begin("valid_token_example");
  fail(new AccountDeletionApi(t->new AccountDeletionApi.WireResult(200,"application/json","{\"status\":\"ok\"}")),"incomplete_retry");
  fail(new AccountDeletionApi(t->new AccountDeletionApi.WireResult(200,"text/html","{}")),"incomplete_retry");
  fail(new AccountDeletionApi(t->new AccountDeletionApi.WireResult(302,"application/json","{}")),"incomplete_retry");
  fail(new AccountDeletionApi(t->new AccountDeletionApi.WireResult(403,null,null)),"reauthentication_required");
  fail(new AccountDeletionApi(t->new AccountDeletionApi.WireResult(401,null,null)),"authentication_required");
  fail(new AccountDeletionApi(t->new AccountDeletionApi.WireResult(429,null,null)),"rate_limited");
  fail(new AccountDeletionApi(t->new AccountDeletionApi.WireResult(503,null,null)),"incomplete_retry");
  System.out.println("Account deletion protocol mock tests passed. No account was deleted.");
 }
}

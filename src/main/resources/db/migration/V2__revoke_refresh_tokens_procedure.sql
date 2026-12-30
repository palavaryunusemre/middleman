CREATE OR REPLACE PROCEDURE revoke_user_refresh_tokens (p_user_id IN NUMBER) AS
BEGIN
    UPDATE refresh_tokens
       SET revoked_at = SYSTIMESTAMP
     WHERE user_id = p_user_id
       AND revoked_at IS NULL;
END;
/

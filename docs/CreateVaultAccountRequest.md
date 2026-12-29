

# CreateVaultAccountRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**name** | **String** | Account Name |  [optional] |
|**hiddenOnUI** | **Boolean** | Optional - if true, the created account and all related transactions will not be shown on Fireblocks console |  [optional] |
|**customerRefId** | **String** | Optional - Sets a customer reference ID |  [optional] |
|**autoFuel** | **Boolean** | Optional - Sets the autoFuel property of the vault account |  [optional] |
|**vaultType** | [**VaultTypeEnum**](#VaultTypeEnum) | Type of vault account. The default type will be set to MPC. If the workspace does not support the selected type, it will return an error.  |  [optional] |
|**autoAssign** | **Boolean** | Applicable only when the vault account type is KEY_LINK. For MPC, this parameter will be ignored. If set to true and there are available keys, random keys will be assigned to the newly created vault account. If set to true and there are no available keys to be assigned, it will return an error. If set to false, the vault account will be created without any keys.  |  [optional] |
|**tagIds** | **Set&lt;UUID&gt;** | Optional - IDs of the tags to attach to the new vault account. The vault account and its tags are created together; if the tags cannot be attached, the vault account is not created. Attaching protected tags requires the &#x60;auto_approve_protected_tags_on_vault_creation&#x60; tags setting to be enabled for the workspace (see &#x60;PUT /tags_settings/auto_approve_protected_tags_on_vault_creation&#x60;). |  [optional] |



## Enum: VaultTypeEnum

| Name | Value |
|---- | -----|
| MPC | &quot;MPC&quot; |
| KEY_LINK | &quot;KEY_LINK&quot; |




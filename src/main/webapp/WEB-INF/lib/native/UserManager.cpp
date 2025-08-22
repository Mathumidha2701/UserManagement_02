

#include <jni.h>
#include <windows.h>
#include <lm.h>            // NetUserAdd/Del/SetInfo, NetUserGetLocalGroups
#include <lmapibuf.h>      
#include <vector>
#include <string>
#include "com_example_UserManagement_UserManager.h"

static std::wstring jstringToWString(JNIEnv* env, jstring jstr) {
    if (!jstr) return L"";
    const jchar* raw = env->GetStringChars(jstr, nullptr);
    jsize len = env->GetStringLength(jstr);
    std::wstring out(reinterpret_cast<const wchar_t*>(raw), static_cast<size_t>(len));
    env->ReleaseStringChars(jstr, raw);
    return out;
}

// Checks whether "name" equals "Administrators" 
static bool isAdministratorsName(const wchar_t* name) {
    if (!name) return false;
    return _wcsicmp(name, L"Administrators") == 0;
}


extern "C" {

// Validate Windows local credentials using LogonUserW
JNIEXPORT jboolean JNICALL
Java_com_example_UserManagement_UserManager_validateWindowsUser
  (JNIEnv* env, jobject /*obj*/, jstring jusername, jstring jpassword) {

    std::wstring username = jstringToWString(env, jusername);
    std::wstring password = jstringToWString(env, jpassword);

    // Treat as local machine account; domain can be nullptr or L"."
    HANDLE hToken = nullptr;
    BOOL ok = LogonUserW(
        username.c_str(),
        nullptr,                              // local machine
        password.c_str(),
        LOGON32_LOGON_INTERACTIVE,
        LOGON32_PROVIDER_DEFAULT,
        &hToken
    );

    if (ok && hToken) {
        CloseHandle(hToken);
        return JNI_TRUE;
    }
    return JNI_FALSE;
}

// Check if a *user account* is a member of local Administrators.
// Uses NetUserGetLocalGroups
JNIEXPORT jboolean JNICALL
Java_com_example_UserManagement_UserManager_isWindowsAdmin
  (JNIEnv* env, jobject /*obj*/, jstring jusername) {

    std::wstring username = jstringToWString(env, jusername);

    DWORD level = 0;
    DWORD prefmaxlen = MAX_PREFERRED_LENGTH;
    DWORD entriesRead = 0, totalEntries = 0;
    LPLOCALGROUP_USERS_INFO_0 pBuf = nullptr;

    NET_API_STATUS status = NetUserGetLocalGroups(
        nullptr,                    // local computer
        username.c_str(),
        level,
        LG_INCLUDE_INDIRECT,
        (LPBYTE*)&pBuf,
        prefmaxlen,
        &entriesRead,
        &totalEntries
    );

    if (status != NERR_Success || pBuf == nullptr) {
        if (pBuf) NetApiBufferFree(pBuf);
        return JNI_FALSE;
    }

    bool isAdmin = false;
    for (DWORD i = 0; i < entriesRead; ++i) {
        if (isAdministratorsName(pBuf[i].lgrui0_name)) {
            isAdmin = true;
            break;
        }
    }
    NetApiBufferFree(pBuf);
    return isAdmin ? JNI_TRUE : JNI_FALSE;
}

} // extern "C"


extern "C" {

// Create a local user using NetUserAdd (USER_INFO_1)
JNIEXPORT jboolean JNICALL
Java_com_example_UserManagement_UserManager_createUser
  (JNIEnv* env, jobject /*obj*/, jstring jusername, jstring jpassword) {

    std::wstring username = jstringToWString(env, jusername);
    std::wstring password = jstringToWString(env, jpassword);

    USER_INFO_1 ui{};
    ui.usri1_name        = const_cast<LPWSTR>(username.c_str());
    ui.usri1_password    = const_cast<LPWSTR>(password.c_str());
    ui.usri1_priv        = USER_PRIV_USER;
    ui.usri1_home_dir    = nullptr;
    ui.usri1_comment     = nullptr;
    ui.usri1_flags       = UF_SCRIPT | UF_DONT_EXPIRE_PASSWD; // simple defaults
    ui.usri1_script_path = nullptr;

    DWORD parm_err = 0;
    NET_API_STATUS n = NetUserAdd(nullptr, 1, reinterpret_cast<LPBYTE>(&ui), &parm_err);
    return (n == NERR_Success) ? JNI_TRUE : JNI_FALSE;
}

// Delete a local user using NetUserDel
JNIEXPORT jboolean JNICALL
Java_com_example_UserManagement_UserManager_deleteUser
  (JNIEnv* env, jobject /*obj*/, jstring jusername) {

    std::wstring username = jstringToWString(env, jusername);
    NET_API_STATUS n = NetUserDel(nullptr, username.c_str());
    return (n == NERR_Success) ? JNI_TRUE : JNI_FALSE;
}

// Update a user's password using NetUserSetInfo level 1003 (USER_INFO_1003)
JNIEXPORT jboolean JNICALL
Java_com_example_UserManagement_UserManager_updateUser
  (JNIEnv* env, jobject /*obj*/, jstring jusername, jstring jnewPassword) {

    std::wstring username    = jstringToWString(env, jusername);
    std::wstring newPassword = jstringToWString(env, jnewPassword);

    USER_INFO_1003 ui{};
    ui.usri1003_password = const_cast<LPWSTR>(newPassword.c_str());

    NET_API_STATUS n = NetUserSetInfo(
        nullptr,                           // local machine
        username.c_str(),
        1003,                              // set password
        reinterpret_cast<LPBYTE>(&ui),
        nullptr
    );
    return (n == NERR_Success) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jobject JNICALL Java_com_example_UserManagement_UserManager_listAllUsers
  (JNIEnv *env, jobject obj) {
    LPUSER_INFO_0 pBuf = NULL;
    DWORD dwLevel = 0;
    DWORD dwPrefMaxLen = MAX_PREFERRED_LENGTH;
    DWORD dwEntriesRead = 0;
    DWORD dwTotalEntries = 0;
    NET_API_STATUS nStatus;

    std::vector<std::wstring> userList;

    nStatus = NetUserEnum(NULL, dwLevel, FILTER_NORMAL_ACCOUNT,
                          (LPBYTE*)&pBuf, dwPrefMaxLen,
                          &dwEntriesRead, &dwTotalEntries, NULL);

    if ((nStatus == NERR_Success || nStatus == ERROR_MORE_DATA) && pBuf != NULL) {
        LPUSER_INFO_0 pTmpBuf;
        DWORD i;
        for (i = 0, pTmpBuf = pBuf; i < dwEntriesRead; i++, pTmpBuf++) {
            if (pTmpBuf != NULL) {
                userList.push_back(pTmpBuf->usri0_name);
            }
        }
    }

    if (pBuf != NULL) {
        NetApiBufferFree(pBuf);
    }

    // Convert vector<wstring> -> java.util.ArrayList<String>
    jclass arrayListClass = env->FindClass("java/util/ArrayList");
    jmethodID init = env->GetMethodID(arrayListClass, "<init>", "()V");
    jobject arrayListObj = env->NewObject(arrayListClass, init);

    jmethodID addMethod = env->GetMethodID(arrayListClass, "add", "(Ljava/lang/Object;)Z");

    for (const auto &u : userList) {
        jstring juser = env->NewString((const jchar*)u.c_str(), (jsize)u.size());
        env->CallBooleanMethod(arrayListObj, addMethod, juser);
    }

    return arrayListObj;
}
} // extern "C"

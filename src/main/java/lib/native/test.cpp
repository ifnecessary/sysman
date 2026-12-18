#include <windows.h>
#include <oleauto.h>

#include <string>
#include <vector>
#include <map>
#include <winevt.h>

static const wchar_t *PROVIDER = L"Microsoft-Windows-WindowsUpdateClient";

static std::wstring FormatEventMessage(EVT_HANDLE pub, EVT_HANDLE ev)
{
    DWORD used = 0;
    EvtFormatMessage(pub, ev, 0, 0, NULL, EvtFormatMessageEvent, 0, NULL, &used);
    if (GetLastError() != ERROR_INSUFFICIENT_BUFFER || used == 0)
        return L"";
    std::vector<wchar_t> buf(used);
    if (!EvtFormatMessage(pub, ev, 0, 0, NULL, EvtFormatMessageEvent,
                          used, buf.data(), &used))
        return L"";
    return buf.data();
}

static std::wstring EventDate(EVT_HANDLE ev)
{
    DWORD used = 0, props = 0;
    EvtRender(NULL, ev, EvtRenderEventXml, 0, NULL, &used, &props);
    if (used == 0)
        return L"";
    std::vector<wchar_t> buf(used);
    if (!EvtRender(NULL, ev, EvtRenderEventXml, used * sizeof(wchar_t),
                   buf.data(), &used, &props))
        return L"";
    std::wstring xml(buf.data());
    size_t p = xml.find(L"SystemTime='");
    if (p == std::wstring::npos)
        return L"";
    return xml.substr(p + 12, 10);
}

static std::wstring ExtractTitle(const std::wstring &msg)
{
    size_t p = msg.find(L"update: ");
    if (p == std::wstring::npos)
        return msg;
    std::wstring t = msg.substr(p + 8);
    while (!t.empty() && (t.back() == L'\r' || t.back() == L'\n' || t.back() == L' '))
        t.pop_back();
    return t;
}

static std::wstring Categorize(const std::wstring &t)
{
    auto has = [&](const wchar_t *s)
    { return t.find(s) != std::wstring::npos; };
    if (has(L"Windows 11, version") || has(L"Windows 10, version") || has(L"Feature"))
        return L"Feature Updates";
    if (has(L"Driver") || has(L"driver"))
        return L"Driver Updates";
    if (has(L"Definition") || has(L"Defender"))
        return L"Definition Updates";
    if (has(L"Security") || has(L"Preview") || has(L"Cumulative") || has(L".NET") || has(L"Update (KB"))
        return L"Quality Updates";
    return L"Other Updates";
}

typedef struct
{
    std::wstring date, title;
} Row;

static std::map<std::wstring, std::vector<Row>> getUpdates()
{
    EVT_HANDLE query = EvtQuery(NULL, L"System",
                                L"*[System[Provider[@Name='Microsoft-Windows-WindowsUpdateClient'] and (EventID=19)]]",
                                EvtQueryChannelPath | EvtQueryReverseDirection);
    if (!query)
    {
        wprintf(L"EvtQuery failed: %lu\n", GetLastError());
    }

    EVT_HANDLE pub = EvtOpenPublisherMetadata(NULL, PROVIDER, NULL, 0, 0);
    if (!pub)
    {
        wprintf(L"EvtOpenPublisherMetadata failed: %lu\n", GetLastError());
        EvtClose(query);
    }

    std::map<std::wstring, std::vector<Row>> groups;

    EVT_HANDLE events[16];
    DWORD returned = 0;
    while (EvtNext(query, 16, events, INFINITE, 0, &returned))
    {
        for (DWORD i = 0; i < returned; i++)
        {
            std::wstring msg = FormatEventMessage(pub, events[i]);
            std::wstring title = ExtractTitle(msg);
            std::wstring date = EventDate(events[i]);
            if (!title.empty())
                groups[Categorize(title)].push_back({date, title});
            EvtClose(events[i]);
        }
    }

    EvtClose(pub);
    EvtClose(query);

    return groups;
}

int main()
{
    // returns ArrayList<String>

    std::map<std::wstring, std::vector<Row>> groups = getUpdates();

    const wchar_t *order[] = {L"Feature Updates", L"Quality Updates",
                              L"Driver Updates", L"Definition Updates", L"Other Updates"};
    for (const wchar_t *name : order)
    {
        auto group = groups.find(name);

        if (group == groups.end())
            continue;

        const wchar_t *x = group->first.c_str();
        wprintf(L"--------------------- %s ---------------------\n", x);
        std::vector<Row> ls = group->second;
        for (Row mem : ls)
        {
            const wchar_t *date = mem.date.c_str();
            const wchar_t *title = mem.title.c_str();
            wprintf(L"Title: %s --- Date: %date", title, date);
        }
        printf("---------------------------------------------------------------");
        // add those strings to ArrayList<String>
        // wprintf(L"\n%ls (%zu)\n", name, group->second.size());
        // for (auto &r : group->second)
        //     wprintf(L"  %ls  %ls\n", r.date.c_str(), r.title.c_str());
    }
    return 0;
}

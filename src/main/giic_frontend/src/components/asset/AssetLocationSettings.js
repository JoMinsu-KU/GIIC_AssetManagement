import React, { useCallback, useEffect, useState } from 'react';
import { createLocation, getAdminLocations } from '../../api/settings';

const errorText = (error) => error?.response?.data?.error?.message
    || error?.response?.data?.message || '요청을 처리하지 못했습니다.';

const AssetLocationSettings = () => {
    const [locations, setLocations] = useState([]);
    const [name, setName] = useState('');
    const [search, setSearch] = useState('');
    const [loading, setLoading] = useState(true);
    const [busy, setBusy] = useState(false);
    const [message, setMessage] = useState('');
    const [loadError, setLoadError] = useState('');

    const refreshLocations = useCallback(async () => {
        setLoading(true);
        setLoadError('');
        try {
            setLocations(await getAdminLocations());
        } catch (error) {
            setLoadError(errorText(error));
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => { refreshLocations(); }, [refreshLocations]);

    const handleCreate = async (event) => {
        event.preventDefault();
        if (busy || !name.trim()) return;
        setBusy(true);
        setMessage('');
        try {
            const created = await createLocation(name.trim());
            setLocations((current) => [...new Set([...current, created])]
                .sort((first, second) => first.localeCompare(second, 'ko')));
            setName('');
            setSearch('');
            setMessage(`‘${created}’ 장소를 등록했습니다. 자산 등록·수정 및 이관 신청에서 선택할 수 있습니다.`);
        } catch (error) {
            setMessage(errorText(error));
        } finally {
            setBusy(false);
        }
    };

    const visibleLocations = locations.filter((location) =>
        location.toLocaleLowerCase('ko').includes(search.trim().toLocaleLowerCase('ko')));

    return <>
        <div className="settings-section-title"><h2>장소 관리</h2>
            <button type="button" onClick={refreshLocations} disabled={loading || busy}>새로고침</button></div>
        <p className="settings-note">새 비치장소를 미리 등록하면 자산 등록·수정 및 이관 신청에서 선택할 수 있습니다. 기존 자산에 입력된 장소도 함께 표시됩니다.</p>
        {message && <div className="settings-message" role="status">{message}</div>}
        <form className="settings-panel settings-location-create" onSubmit={handleCreate}>
            <h3>신규 장소 등록</h3>
            <label htmlFor="new-location-name">장소 이름</label>
            <div className="settings-location-form-row">
                <input id="new-location-name" value={name} onChange={(event) => setName(event.target.value)}
                    maxLength={255} placeholder="예: AI연구실 (한마관 3층)" required disabled={busy} />
                <button type="submit" disabled={busy || loading || Boolean(loadError) || !name.trim()}>
                    {busy ? '등록 중...' : '장소 등록'}</button>
            </div>
        </form>
        <div className="settings-panel">
            <div className="settings-section-title"><h3>등록된 장소 ({locations.length}곳)</h3>
                <input type="search" value={search} onChange={(event) => setSearch(event.target.value)}
                    placeholder="장소 이름 검색" aria-label="장소 검색" /></div>
            {loading ? <p className="settings-empty">불러오는 중...</p> : loadError ?
                <p role="alert" className="settings-empty">{loadError} 위의 새로고침을 눌러 다시 시도해주세요.</p> :
                visibleLocations.length > 0 ? <ul className="settings-location-list">
                    {visibleLocations.map((location) => <li key={location}>{location}</li>)}
                </ul> : <p className="settings-empty">{search.trim() ? '검색 결과가 없습니다.' : '등록된 장소가 없습니다.'}</p>}
        </div>
    </>;
};

export default AssetLocationSettings;

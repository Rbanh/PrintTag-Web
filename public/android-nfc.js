// Use Chrome's Web NFC on the website and Android NDEF in the bundled app.
if (window.AndroidNfc) {
    let nextRequest = 0;
    const pendingNfc = new Map();

    window.onAndroidNfc = ({id, error, records, serialNumber}) => {
        const notify = pendingNfc.get(id);
        if (notify) notify({error, records, serialNumber});
    };

    window.NDEFReader = class extends EventTarget {
        async scan({signal}) {
            this.start(null, signal, ({error, records, serialNumber}) => {
                if (error) {
                    this.dispatchEvent(new Event('readingerror'));
                    return;
                }
                const event = new Event('reading');
                event.message = {records: records.map(record => ({
                    recordType: 'mime',
                    mediaType: record.mediaType,
                    data: new DataView(Uint8Array.from(atob(record.data), c => c.charCodeAt(0)).buffer)
                }))};
                event.serialNumber = serialNumber;
                this.dispatchEvent(event);
            });
        }

        write({records}, {signal}) {
            return new Promise((resolve, reject) => {
                const data = records.map(({mediaType, data}) => ({
                    mediaType,
                    data: btoa(Array.from(
                        ArrayBuffer.isView(data)
                            ? new Uint8Array(data.buffer, data.byteOffset, data.byteLength)
                            : new Uint8Array(data),
                        byte => String.fromCharCode(byte)
                    ).join(''))
                }));
                const clean = this.start(data, signal, ({error}) => {
                    clean();
                    if (error) reject(new Error(error));
                    else resolve();
                }, reject);
            });
        }

        start(records, signal, notify, onAbort) {
            signal.throwIfAborted();
            const id = ++nextRequest;
            const clean = () => {
                pendingNfc.delete(id);
                signal.removeEventListener('abort', cancel);
            };
            const cancel = () => {
                clean();
                AndroidNfc.cancel(id);
                if (onAbort) onAbort(new DOMException('NFC operation canceled', 'AbortError'));
            };
            pendingNfc.set(id, notify);
            signal.addEventListener('abort', cancel, {once: true});
            try {
                if (records) AndroidNfc.write(id, JSON.stringify(records));
                else AndroidNfc.scan(id);
            } catch (error) {
                clean();
                throw error;
            }
            return clean;
        }
    };
}
